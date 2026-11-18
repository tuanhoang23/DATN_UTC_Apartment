package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import com.utc.smartapartment.dto.DashboardOverviewDTO;
import com.utc.smartapartment.dto.FacilityBookingDTO;
import com.utc.smartapartment.dto.MaintenanceRequestDTO;
import com.utc.smartapartment.dto.respone.InvoiceResponeDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.repository.VehicleRepository;
import com.utc.smartapartment.service.iDashboardService;
import com.utc.smartapartment.service.iFacilityBookingService;
import com.utc.smartapartment.service.iInvoiceService;
import com.utc.smartapartment.service.iMaintenanceRequestService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DashboardServiceImpl implements iDashboardService {

    ApartmentRepository apartmentRepository;
    ResidentRepository residentRepository;
    iInvoiceService invoiceService;
    iMaintenanceRequestService maintenanceRequestService;
    iFacilityBookingService facilityBookingService;

    @Override
    public DashboardOverviewDTO getOverview() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate now = LocalDate.now();
        int currentMonth = now.getMonthValue(); // 1 - 12
        int currentYear = now.getYear();

        // ================= 1. CĂN HỘ =================
        List<Apartment> apartments = apartmentRepository.findAll();
        int totalApartments = apartments.size();
        int occupiedCount = (int) apartments.stream().filter(a -> a.getStatus() == ApartmentStatus.OWNER_OCCUPIED).count();
        int rentedCount = (int) apartments.stream().filter(a -> a.getStatus() == ApartmentStatus.RENTED).count();
        int availableCount = (int) apartments.stream().filter(a -> a.getStatus() == ApartmentStatus.AVAILABLE).count();
        int maintenanceAptCount = (int) apartments.stream().filter(a -> a.getStatus() == ApartmentStatus.MAINTENANCE).count();
        int livingCount = occupiedCount + rentedCount;
        double occupancyRate = totalApartments > 0
                ? Math.round(((double) livingCount / totalApartments * 100) * 10.0) / 10.0
                : 0.0;

        // ================= 2. CƯ DÂN =================
        List<Resident> residents = residentRepository.findAll();
        int totalResidents = residents.size();
        int headCount = (int) residents.stream().filter(r ->
                "HEAD".equalsIgnoreCase(r.getRelationship()) ||
                "CHỦ HỘ".equalsIgnoreCase(r.getRelationship()) ||
                (r.getResidenceType() != null && "PERMANENT".equalsIgnoreCase(r.getResidenceType().name()))
        ).count();
        int tempCount = Math.max(0, totalResidents - headCount);

        // ================= 3. HÓA ĐƠN & DOANH THU THÁNG =================
        List<InvoiceResponeDTO> allInvoices = invoiceService.findAll();

        // Lọc hóa đơn của tháng hiện tại (Tháng 11/2026)
        List<InvoiceResponeDTO> currentMonthInvoices = allInvoices.stream()
                .filter(i -> i.getBillingMonth() != null &&
                        i.getBillingMonth().getMonthValue() == currentMonth &&
                        i.getBillingMonth().getYear() == currentYear)
                .toList();

        // Nếu tháng hiện tại có hóa đơn thì ưu tiên tính theo tháng hiện tại, nếu chưa có thì tính toàn bộ
        List<InvoiceResponeDTO> targetInvoices = !currentMonthInvoices.isEmpty() ? currentMonthInvoices : allInvoices;

        BigDecimal monthBilled = BigDecimal.ZERO;
        BigDecimal monthCollected = BigDecimal.ZERO;

        for (InvoiceResponeDTO inv : targetInvoices) {
            BigDecimal amt = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
            monthBilled = monthBilled.add(amt);
            if ("PAID".equalsIgnoreCase(inv.getStatus())) {
                monthCollected = monthCollected.add(amt);
            }
        }

        BigDecimal monthDebt = monthBilled.subtract(monthCollected).max(BigDecimal.ZERO);
        int monthRate = monthBilled.compareTo(BigDecimal.ZERO) > 0
                ? monthCollected.multiply(BigDecimal.valueOf(100)).divide(monthBilled, 0, RoundingMode.HALF_UP).intValue()
                : 0;

        // ================= 4. SỰ CỐ KỸ THUẬT =================
        List<MaintenanceRequestDTO> allRequests = maintenanceRequestService.getAll();
        int totalRequests = allRequests.size();
        int pendingRequests = (int) allRequests.stream().filter(r -> r.getStatus() == MaintenanceStatus.PENDING).count();
        int inProgressRequests = (int) allRequests.stream().filter(r ->
                r.getStatus() == MaintenanceStatus.APPROVED || r.getStatus() == MaintenanceStatus.IN_PROGRESS).count();
        int completedRequests = (int) allRequests.stream().filter(r -> r.getStatus() == MaintenanceStatus.COMPLETED).count();
        int resolutionRate = totalRequests > 0
                ? (int) Math.round((double) completedRequests / totalRequests * 100)
                : 100;

        List<FacilityBookingDTO> allBookings = facilityBookingService.getAllBookings();

        // ================= 5. BIỂU ĐỒ 12 THÁNG =================
        double[] monthlyRevenue = new double[12];
        int[] monthlyRequests = new int[12];

        for (InvoiceResponeDTO inv : allInvoices) {
            if (inv.getBillingMonth() != null) {
                int mIdx = inv.getBillingMonth().getMonthValue() - 1;
                if (mIdx >= 0 && mIdx < 12 && inv.getTotalAmount() != null) {
                    monthlyRevenue[mIdx] += inv.getTotalAmount().doubleValue() / 1_000_000.0;
                }
            }
        }

        for (MaintenanceRequestDTO req : allRequests) {
            if (req.getCreatedAt() != null) {
                int mIdx = req.getCreatedAt().getMonthValue() - 1;
                if (mIdx >= 0 && mIdx < 12) {
                    monthlyRequests[mIdx] += 1;
                }
            }
        }

        List<DashboardOverviewDTO.MonthlyChartItemDTO> chartList = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            chartList.add(DashboardOverviewDTO.MonthlyChartItemDTO.builder()
                    .month("T" + (i + 1))
                    .revenue(Math.round(monthlyRevenue[i] * 100.0) / 100.0)
                    .requests(monthlyRequests[i])
                    .isCurrent(i + 1 == currentMonth)
                    .build());
        }

        // ================= 7. CƠ CẤU CĂN HỘ =================
        List<DashboardOverviewDTO.ApartmentBreakdownItemDTO> breakdownList = new ArrayList<>();
        boolean hasRooms = apartments.stream().anyMatch(a -> a.getNumberOfRooms() != null && a.getNumberOfRooms() > 0);

        if (hasRooms) {
            List<Apartment> apt1 = apartments.stream().filter(a -> a.getNumberOfRooms() != null && a.getNumberOfRooms() == 1).toList();
            List<Apartment> apt2 = apartments.stream().filter(a -> a.getNumberOfRooms() != null && a.getNumberOfRooms() == 2).toList();
            List<Apartment> apt3 = apartments.stream().filter(a -> a.getNumberOfRooms() != null && a.getNumberOfRooms() >= 3).toList();

            addRoomBreakdown(breakdownList, "Căn 1 Phòng Ngủ (55m²)", apt1);
            addRoomBreakdown(breakdownList, "Căn 2 Phòng Ngủ (75m²)", apt2);
            addRoomBreakdown(breakdownList, "Căn 3 Phòng Ngủ (110m²)", apt3);
        }

        if (breakdownList.isEmpty()) {
            int tot = Math.max(1, totalApartments);
            int occPct = (int) Math.round((double) occupiedCount / tot * 100);
            int renPct = (int) Math.round((double) rentedCount / tot * 100);
            int avaPct = (int) Math.round((double) availableCount / tot * 100);
            int mtnPct = (int) Math.round((double) maintenanceAptCount / tot * 100);

            breakdownList.add(new DashboardOverviewDTO.ApartmentBreakdownItemDTO("Chủ Hộ Đang Ở (Owner)", occupiedCount + " / " + tot + " Căn (" + occPct + "%)", occPct));
            breakdownList.add(new DashboardOverviewDTO.ApartmentBreakdownItemDTO("Căn Hộ Cho Thuê (Rented)", rentedCount + " / " + tot + " Căn (" + renPct + "%)", renPct));
            breakdownList.add(new DashboardOverviewDTO.ApartmentBreakdownItemDTO("Căn Hộ Còn Trống (Available)", availableCount + " / " + tot + " Căn (" + avaPct + "%)", avaPct));
            if (maintenanceAptCount > 0) {
                breakdownList.add(new DashboardOverviewDTO.ApartmentBreakdownItemDTO("Căn Hộ Đang Bảo Trì", maintenanceAptCount + " / " + tot + " Căn (" + mtnPct + "%)", mtnPct));
            }
        }

        // ================= 8. NHẬT KÝ 10 HOẠT ĐỘNG GẦN ĐÂY NHẤT =================
        List<DashboardOverviewDTO.RecentActivityDTO> activityList = new ArrayList<>();

        // Hóa đơn
        for (InvoiceResponeDTO inv : allInvoices) {
            long ts = 0;
            String dateStr = "Gần đây";
            if (inv.getPaidAt() != null) {
                ts = inv.getPaidAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                dateStr = inv.getPaidAt().format(dateFormatter);
            } else if (inv.getDueDate() != null) {
                ts = inv.getDueDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
                dateStr = inv.getDueDate().format(dateFormatter);
            } else if (inv.getBillingMonth() != null) {
                ts = inv.getBillingMonth().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
                dateStr = inv.getBillingMonth().format(dateFormatter);
            }

            String statusLabel = "Chờ thanh toán";
            String statusType = "warning";
            if ("PAID".equalsIgnoreCase(inv.getStatus())) {
                statusLabel = "Đã thanh toán";
                statusType = "success";
            } else if ("OVERDUE".equalsIgnoreCase(inv.getStatus())) {
                statusLabel = "Quá hạn";
                statusType = "danger";
            }

            BigDecimal amt = inv.getTotalAmount() != null ? inv.getTotalAmount() : BigDecimal.ZERO;
            String monthText = inv.getBillingMonth() != null
                    ? inv.getBillingMonth().format(DateTimeFormatter.ofPattern("MM/yyyy"))
                    : "11/2026";

            activityList.add(DashboardOverviewDTO.RecentActivityDTO.builder()
                    .id("TX-" + inv.getId())
                    .apt(inv.getApartmentCode() != null ? inv.getApartmentCode() : "--")
                    .floor("Căn hộ")
                    .resident(inv.getResidentName() != null ? inv.getResidentName() : "Cư dân")
                    .phone(inv.getPhone() != null ? inv.getPhone() : "--")
                    .type("Phí dịch vụ")
                    .desc("Hóa đơn thu phí tháng " + monthText)
                    .amount(String.format("%,d ₫", amt.longValue()))
                    .date(dateStr)
                    .status(statusLabel)
                    .statusType(statusType)
                    .targetMenu("Hóa đơn & Thu phí")
                    .timestamp(ts)
                    .build());
        }

        // Yêu cầu kỹ thuật
        for (MaintenanceRequestDTO req : allRequests) {
            long ts = 0;
            String dateStr = "Gần đây";
            if (req.getCreatedAt() != null) {
                ts = req.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                dateStr = req.getCreatedAt().format(dateFormatter);
            }

            String statusLabel = "Đang xử lý";
            String statusType = "warning";
            if (req.getStatus() == MaintenanceStatus.COMPLETED) {
                statusLabel = "Đã xong";
                statusType = "success";
            } else if (req.getStatus() == MaintenanceStatus.PENDING) {
                statusLabel = "Chờ duyệt";
                statusType = "info";
            } else if (req.getStatus() == MaintenanceStatus.REJECTED || req.getStatus() == MaintenanceStatus.CANCELLED) {
                statusLabel = "Từ chối";
                statusType = "danger";
            }

            String priorityText = req.getPriority() != null ? req.getPriority().name() : "NORMAL";
            if ("URGENT".equalsIgnoreCase(priorityText)) priorityText = "Khẩn cấp";
            else if ("HIGH".equalsIgnoreCase(priorityText)) priorityText = "Ưu tiên cao";
            else priorityText = "Bình thường";

            activityList.add(DashboardOverviewDTO.RecentActivityDTO.builder()
                    .id("REQ-" + req.getId())
                    .apt(req.getApartmentCode() != null ? req.getApartmentCode() : "--")
                    .floor("Căn hộ")
                    .resident(req.getResidentName() != null ? req.getResidentName() : "Cư dân")
                    .phone(req.getPhone() != null ? req.getPhone() : "--")
                    .type("Báo cáo sự cố")
                    .desc(req.getTitle() != null ? req.getTitle() : "Yêu cầu bảo trì kỹ thuật")
                    .amount(priorityText)
                    .date(dateStr)
                    .status(statusLabel)
                    .statusType(statusType)
                    .targetMenu("Yêu cầu kỹ thuật")
                    .timestamp(ts)
                    .build());
        }

        // Đặt tiện ích
        for (FacilityBookingDTO bk : allBookings) {
            long ts = 0;
            String dateStr = "Gần đây";
            if (bk.getCreatedAt() != null) {
                ts = bk.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                dateStr = bk.getCreatedAt().format(dateFormatter);
            } else if (bk.getBookingDate() != null) {
                ts = bk.getBookingDate().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
                dateStr = bk.getBookingDate().format(dateFormatter);
            }

            String statusLabel = "Chờ duyệt";
            String statusType = "info";
            if ("CONFIRMED".equalsIgnoreCase(bk.getStatus()) || "COMPLETED".equalsIgnoreCase(bk.getStatus()) || "APPROVED".equalsIgnoreCase(bk.getStatus())) {
                statusLabel = "Đã xong";
                statusType = "success";
            } else if ("REJECTED".equalsIgnoreCase(bk.getStatus()) || "CANCELLED".equalsIgnoreCase(bk.getStatus())) {
                statusLabel = "Đã hủy";
                statusType = "danger";
            }

            BigDecimal fee = bk.getTotalAmount() != null ? bk.getTotalAmount() : (bk.getFee() != null ? bk.getFee() : BigDecimal.ZERO);
            String feeStr = fee.compareTo(BigDecimal.ZERO) > 0 ? String.format("%,d ₫", fee.longValue()) : "Miễn phí";

            activityList.add(DashboardOverviewDTO.RecentActivityDTO.builder()
                    .id("FAC-" + bk.getId())
                    .apt(bk.getApartmentCode() != null ? bk.getApartmentCode() : "--")
                    .floor("Căn hộ")
                    .resident(bk.getResidentName() != null ? bk.getResidentName() : "Cư dân")
                    .phone(bk.getPhone() != null ? bk.getPhone() : "--")
                    .type("Thẻ & Tiện ích")
                    .desc("Đặt " + (bk.getFacilityName() != null ? bk.getFacilityName() : "tiện ích nội khu"))
                    .amount(feeStr)
                    .date(dateStr)
                    .status(statusLabel)
                    .statusType(statusType)
                    .targetMenu("Tiện ích & Đặt chỗ")
                    .timestamp(ts)
                    .build());
        }

        // Sắp xếp bản ghi mới nhất lên đầu và lấy đúng 10 bản ghi
        List<DashboardOverviewDTO.RecentActivityDTO> top10Activities = activityList.stream()
                .sorted(Comparator.comparingLong(DashboardOverviewDTO.RecentActivityDTO::getTimestamp).reversed())
                .limit(10)
                .toList();

        // ================= ĐÓNG GÓI DTO =================
        return DashboardOverviewDTO.builder()
                .totalApartments(totalApartments)
                .livingApartments(livingCount)
                .availableApartments(availableCount)
                .maintenanceApartments(maintenanceAptCount)
                .occupancyRate(occupancyRate)
                .totalResidents(totalResidents)
                .headResidents(headCount)
                .tempResidents(tempCount)
                .monthBilled(monthBilled)
                .monthCollected(monthCollected)
                .monthDebt(monthDebt)
                .monthRate(monthRate)
                .totalRequests(totalRequests)
                .pendingRequests(pendingRequests)
                .inProgressRequests(inProgressRequests)
                .completedRequests(completedRequests)
                .resolutionRate(resolutionRate)
                .monthlyChart(chartList)
                .apartmentBreakdown(breakdownList)
                .recentActivities(top10Activities)
                .build();
    }

    private void addRoomBreakdown(List<DashboardOverviewDTO.ApartmentBreakdownItemDTO> list, String label, List<Apartment> aptList) {
        if (!aptList.isEmpty()) {
            int tot = aptList.size();
            int occ = (int) aptList.stream().filter(a -> a.getStatus() == ApartmentStatus.OWNER_OCCUPIED || a.getStatus() == ApartmentStatus.RENTED).count();
            int pct = (int) Math.round((double) occ / tot * 100);
            list.add(new DashboardOverviewDTO.ApartmentBreakdownItemDTO(label, occ + " / " + tot + " (" + pct + "%)", pct));
        }
    }
}
