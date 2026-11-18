package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DashboardOverviewDTO {

    // 1. KPI Căn hộ
    int totalApartments;
    int livingApartments; // Chủ hộ ở + Cho thuê
    int availableApartments;
    int maintenanceApartments;
    double occupancyRate;

    // 2. KPI Cư dân
    int totalResidents;
    int headResidents;
    int tempResidents;

    // 3. KPI Doanh thu tháng (Tháng hiện tại)
    BigDecimal monthBilled;
    BigDecimal monthCollected;
    BigDecimal monthDebt;
    int monthRate; // % đã thu

    // 4. KPI Sự cố kỹ thuật
    int totalRequests;
    int pendingRequests;
    int inProgressRequests;
    int completedRequests;
    int resolutionRate; // % hoàn thành đúng hạn

    // 5. Biểu đồ 12 tháng (Doanh thu & Sự cố theo từng tháng T1 -> T12)
    List<MonthlyChartItemDTO> monthlyChart;

    // 6. Cơ cấu căn hộ (Phân bổ theo số phòng ngủ hoặc trạng thái)
    List<ApartmentBreakdownItemDTO> apartmentBreakdown;

    // 7. Danh sách 10 hoạt động/giao dịch mới nhất
    List<RecentActivityDTO> recentActivities;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class MonthlyChartItemDTO {
        String month; // T1, T2, ... T12
        double revenue; // Triệu đồng
        int requests; // Số lượng sự cố
        boolean isCurrent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class ApartmentBreakdownItemDTO {
        String label;
        String countText;
        int percent;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE)
    public static class RecentActivityDTO {
        String id;
        String apt;
        String floor;
        String resident;
        String phone;
        String type; // "Phí dịch vụ" | "Báo cáo sự cố" | "Thẻ & Tiện ích"
        String desc;
        String amount;
        String date;
        String status;
        String statusType; // "success" | "warning" | "danger" | "info"
        String targetMenu;
        long timestamp; // Dùng để sắp xếp
    }
}
