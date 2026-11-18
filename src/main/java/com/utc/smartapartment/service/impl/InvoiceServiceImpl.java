package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.InvoiceStatus;
import com.utc.smartapartment.Enum.PaymentStatus;
import com.utc.smartapartment.dto.BatchInvoiceRequestDTO;
import com.utc.smartapartment.dto.ConfirmPaymentDTO;
import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.dto.respone.BatchInvoiceItemResultDTO;
import com.utc.smartapartment.dto.respone.BatchInvoiceResponseDTO;
import com.utc.smartapartment.dto.respone.InvoiceResponeDTO;
import com.utc.smartapartment.dto.respone.QrPaymentResponse;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.mapper.InvoiceMapper;
import com.utc.smartapartment.mapper.PaymentMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iInvoiceService;
import com.utc.smartapartment.service.iVehicleService;
import com.utc.smartapartment.service.iVietQrService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceServiceImpl implements iInvoiceService {
    InvoiceRepository invoiceRepository;
    ApartmentRepository apartmentRepository;
    ElectricityRecordRepository electricityRecordRepository;
    WaterRecordRepository waterRecordRepository;
    InvoiceMapper invoiceMapper;
    PaymentRepository paymentRepository;
    iVietQrService vietQRService;
    PaymentMapper paymentMapper;
    iVehicleService vehicleService;
    FacilityBookingRepository facilityBookingRepository;
    com.utc.smartapartment.service.iExtraFeeService extraFeeService;

    @NonFinal
    @Value("${vietqr.bank-code}")
    private String bankCode;

    @NonFinal
    @Value("${vietqr.account-number}")
    private String accountNumber;

    @NonFinal
    @Value("${vietqr.account-name}")
    private String accountName;

    @NonFinal
    @Value("${apartment.pricing.service-fee-per-m2:10000}")
    private BigDecimal defaultServiceFeeRate;


    @Override
    public List<InvoiceResponeDTO> findAll() {
        return invoiceRepository.findAllInvoiceCustom()
                .stream()
                .map(invoiceMapper::toResponseDTO)
                .toList();
    }

    @Override
    public Optional<Invoice> findById(Long id) {
        return invoiceRepository.findById(id);
    }

    @Override
    public Optional<Invoice> findByInvoiceCode(String code) {
        return invoiceRepository.findByInvoiceCode(code);
    }

    @Override
    public List<InvoiceDTO> findByApartmentId(Long apartmentId) {
        List<Invoice> invoiceList = invoiceRepository.findByApartmentId(apartmentId);
        return invoiceList.stream().map(invoiceMapper::toDto).toList();
    }

    @Override
    public List<Invoice> findByBillingMonth(LocalDate billingMonth) {
        return invoiceRepository.findByBillingMonth(billingMonth);
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        invoiceRepository.deleteById(id);
    }

    @Override
    public List<InvoiceDTO> findUnpaidInvoices() {
        List<InvoiceStatus> statuses = List.of(
                InvoiceStatus.UNPAID,
                InvoiceStatus.PARTIALLY_PAID,
                InvoiceStatus.OVERDUE
        );

        return invoiceRepository
                .findByStatusIn(statuses)
                .stream()
                .map(invoiceMapper::toDto)
                .toList();
    }

    @Override
    public BigDecimal calculatePaidAmount(Long invoiceId) {
        List<Payment> payments =
                paymentRepository.findByInvoiceIdAndStatus(
                        invoiceId,
                        PaymentStatus.SUCCESS
                );

        return payments.stream()
                .map(Payment::getAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    @Override
    public BigDecimal calculateRemainingAmount(Invoice invoice, BigDecimal paidAmount) {
        return invoice.getTotalAmount()
                .subtract(paidAmount);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public InvoiceDTO save(InvoiceDTO invoice) {

        Apartment apartment = apartmentRepository
                .findById(invoice.getApartmentId())
                .orElseThrow(
                        () -> new BusinessException(
                                "Không tìm thấy căn hộ"
                        )
                );

        if (invoiceRepository.existsByApartmentIdAndBillingMonth(
                invoice.getApartmentId(),
                invoice.getBillingMonth())) {

            throw new BusinessException(
                    "Căn hộ đã có hóa đơn trong tháng này"
            );
        }

        LocalDate startDate = invoice.getBillingMonth().withDayOfMonth(1);
        LocalDate endDate = invoice.getBillingMonth().withDayOfMonth(
                invoice.getBillingMonth().lengthOfMonth()
        );

        Long idFindRecord = invoice.getApartmentId();

        // 1. Tiền điện: Lấy theo dữ liệu truyền lên (mặc định = 0 nếu không áp dụng)
        BigDecimal electricityFee = invoice.getElectricityFee() != null ? invoice.getElectricityFee() : BigDecimal.ZERO;

        // 2. Tiền nước: Lấy theo dữ liệu truyền lên (mặc định = 0 nếu không áp dụng)
        BigDecimal waterFee = invoice.getWaterFee() != null ? invoice.getWaterFee() : BigDecimal.ZERO;

        // 3. Phí dịch vụ: Nếu người dùng không nhập tay, tự động tính = diện tích * đơn giá m2
        BigDecimal serviceFee = invoice.getServiceFee();
        if (serviceFee == null) {
            BigDecimal area = apartment.getArea() != null ? apartment.getArea() : BigDecimal.ZERO;
            BigDecimal rate = defaultServiceFeeRate != null ? defaultServiceFeeRate : BigDecimal.valueOf(10000);
            serviceFee = area.multiply(rate);
        }

        // 4. Phí gửi xe: Nếu người dùng không nhập tay, tự động tính từ danh sách xe của căn hộ
        BigDecimal parkingFee = invoice.getParkingFee();
        if (parkingFee == null) {
            parkingFee = vehicleService.calculateMonthlyParkingFee(apartment.getId());
        }
        if (parkingFee == null) {
            parkingFee = BigDecimal.ZERO;
        }

        // 5. Phí tiện ích: Nếu người dùng không nhập tay, tự động gom từ các lượt đặt sân/tiện ích trong tháng
        BigDecimal facilityFee = invoice.getFacilityFee();
        if (facilityFee == null) {
            facilityFee = facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(idFindRecord, startDate, endDate);
        }
        if (facilityFee == null) {
            facilityFee = BigDecimal.ZERO;
        }

        // 6. Phí khác: Nếu người dùng không chỉ định, tự động gom từ bảng chi phí phát sinh (ExtraFee)
        BigDecimal otherFee = invoice.getOtherFee();
        if (otherFee == null) {
            otherFee = extraFeeService.calculatePendingFee(idFindRecord, invoice.getBillingMonth().toString());
        }
        if (otherFee == null) {
            otherFee = BigDecimal.ZERO;
        }

        BigDecimal totalAmount = serviceFee
                .add(electricityFee)
                .add(waterFee)
                .add(parkingFee)
                .add(facilityFee)
                .add(otherFee);

        Invoice invoiceRecord = new Invoice();
        invoiceRecord.setApartment(apartment);
        invoiceRecord.setBillingMonth(invoice.getBillingMonth());
        invoiceRecord.setServiceFee(serviceFee);
        invoiceRecord.setElectricityFee(electricityFee);
        invoiceRecord.setWaterFee(waterFee);
        invoiceRecord.setParkingFee(parkingFee);
        invoiceRecord.setFacilityFee(facilityFee);
        invoiceRecord.setOtherFee(otherFee);
        invoiceRecord.setTotalAmount(totalAmount);
        invoiceRecord.setDueDate(invoice.getDueDate() != null ? invoice.getDueDate() : invoiceRecord.getBillingMonth().plusDays(15));
        invoiceRecord.setStatus(InvoiceStatus.UNPAID);

        invoiceRecord.setInvoiceCode(
                generateInvoiceCode(
                        invoiceRecord.getApartment().getId(),
                        invoiceRecord.getBillingMonth()
                )
        );

        Invoice savedInvoice = invoiceRepository.save(invoiceRecord);

        // Đánh dấu các khoản phí phát sinh của căn hộ trong tháng đã được đưa vào hóa đơn (BILLED)
        extraFeeService.markAsBilled(idFindRecord, startDate, endDate, savedInvoice);

        return invoiceMapper.toDto(savedInvoice);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public BatchInvoiceResponseDTO generateBatchInvoices(BatchInvoiceRequestDTO request) {
        if (request == null || request.getBillingMonth() == null) {
            throw new BusinessException("Tháng lập hóa đơn không được để trống");
        }

        LocalDate billingMonth = request.getBillingMonth();
        LocalDate startDate = billingMonth.withDayOfMonth(1);
        LocalDate endDate = billingMonth.withDayOfMonth(billingMonth.lengthOfMonth());

        BigDecimal serviceFeeRate = request.getServiceFeeRate() != null
                ? request.getServiceFeeRate()
                : (defaultServiceFeeRate != null ? defaultServiceFeeRate : BigDecimal.valueOf(10000));

        LocalDate dueDate = request.getDueDate() != null
                ? request.getDueDate()
                : billingMonth.plusDays(15);

        List<Apartment> apartments;
        if (request.getBuildingId() != null) {
            apartments = apartmentRepository.findByFloorBuildingId(request.getBuildingId());
        } else {
            apartments = apartmentRepository.findAll();
        }

        List<BatchInvoiceItemResultDTO> details = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int skippedCount = 0;
        int failedCount = 0;

        for (Apartment apartment : apartments) {
            try {
                Long aptId = apartment.getId();
                Optional<Invoice> existingOpt = invoiceRepository.findByApartmentIdAndBillingMonth(aptId, billingMonth);

                if (existingOpt.isPresent()) {
                    if (!Boolean.TRUE.equals(request.getOverrideExisting())) {
                        skippedCount++;
                        details.add(BatchInvoiceItemResultDTO.builder()
                                .apartmentId(aptId)
                                .apartmentCode(apartment.getApartmentCode())
                                .invoiceId(existingOpt.get().getId())
                                .invoiceCode(existingOpt.get().getInvoiceCode())
                                .totalAmount(existingOpt.get().getTotalAmount())
                                .status("SKIPPED")
                                .message("Căn hộ đã có hóa đơn trong tháng này")
                                .build());
                        continue;
                    }
                }

                // 1. Tiền điện
                BigDecimal electricityFee = electricityRecordRepository
                        .findByApartmentIdAndReadingMonthBetween(aptId, startDate, endDate)
                        .map(ElectricityRecord::getTotalAmount)
                        .orElse(BigDecimal.ZERO);

                // 2. Tiền nước
                BigDecimal waterFee = waterRecordRepository
                        .findByApartmentIdAndReadingMonthBetween(aptId, startDate, endDate)
                        .map(WaterRecord::getTotalAmount)
                        .orElse(BigDecimal.ZERO);

                // 3. Phí dịch vụ = diện tích * đơn giá
                BigDecimal area = apartment.getArea() != null ? apartment.getArea() : BigDecimal.ZERO;
                BigDecimal serviceFee = area.multiply(serviceFeeRate);

                // 4. Phí gửi xe từ VehicleService
                BigDecimal parkingFee = vehicleService.calculateMonthlyParkingFee(aptId);
                if (parkingFee == null) {
                    parkingFee = BigDecimal.ZERO;
                }

                // 5. Phí tiện ích từ FacilityBookingRepository
                BigDecimal facilityFee = facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(aptId, startDate, endDate);
                if (facilityFee == null) {
                    facilityFee = BigDecimal.ZERO;
                }

                // 6. Phí khác: Tự động gom từ bảng ExtraFee (các khoản chờ thu trong tháng)
                BigDecimal otherFee = extraFeeService.calculatePendingFee(aptId, billingMonth.toString());
                if (otherFee == null) {
                    otherFee = BigDecimal.ZERO;
                }

                BigDecimal totalAmount = serviceFee
                        .add(electricityFee)
                        .add(waterFee)
                        .add(parkingFee)
                        .add(facilityFee)
                        .add(otherFee);

                Invoice invoiceRecord = existingOpt.orElseGet(Invoice::new);
                invoiceRecord.setApartment(apartment);
                invoiceRecord.setBillingMonth(billingMonth);
                invoiceRecord.setServiceFee(serviceFee);
                invoiceRecord.setElectricityFee(electricityFee);
                invoiceRecord.setWaterFee(waterFee);
                invoiceRecord.setParkingFee(parkingFee);
                invoiceRecord.setFacilityFee(facilityFee);
                invoiceRecord.setOtherFee(otherFee);
                invoiceRecord.setTotalAmount(totalAmount);
                invoiceRecord.setDueDate(dueDate);
                if (invoiceRecord.getStatus() == null) {
                    invoiceRecord.setStatus(InvoiceStatus.UNPAID);
                }
                if (invoiceRecord.getInvoiceCode() == null) {
                    invoiceRecord.setInvoiceCode(generateInvoiceCode(aptId, billingMonth));
                }

                Invoice saved = invoiceRepository.save(invoiceRecord);

                // Tự động đánh dấu các khoản phát sinh đã đưa vào hóa đơn hàng loạt
                extraFeeService.markAsBilled(aptId, startDate, endDate, saved);

                successCount++;
                details.add(BatchInvoiceItemResultDTO.builder()
                        .apartmentId(aptId)
                        .apartmentCode(apartment.getApartmentCode())
                        .invoiceId(saved.getId())
                        .invoiceCode(saved.getInvoiceCode())
                        .totalAmount(saved.getTotalAmount())
                        .status(existingOpt.isPresent() ? "UPDATED" : "CREATED")
                        .message(existingOpt.isPresent() ? "Cập nhật hóa đơn thành công" : "Tạo mới hóa đơn thành công")
                        .build());
            } catch (Exception ex) {
                failedCount++;
                errors.add("Căn hộ " + apartment.getApartmentCode() + " lỗi: " + ex.getMessage());
                details.add(BatchInvoiceItemResultDTO.builder()
                        .apartmentId(apartment.getId())
                        .apartmentCode(apartment.getApartmentCode())
                        .status("FAILED")
                        .message(ex.getMessage())
                        .build());
            }
        }

        return BatchInvoiceResponseDTO.builder()
                .billingMonth(billingMonth)
                .totalApartments(apartments.size())
                .successCount(successCount)
                .skippedCount(skippedCount)
                .failedCount(failedCount)
                .details(details)
                .errors(errors)
                .build();
    }


    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Override
    public QrPaymentResponse generatePaymentQR(Long invoiceId) {

        Invoice invoice =
                invoiceRepository.findById(invoiceId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "Không tìm thấy hóa đơn"
                                )
                        );

        BigDecimal paidAmount =
                calculatePaidAmount(invoiceId);

        BigDecimal remainingAmount =
                calculateRemainingAmount(
                        invoice,
                        paidAmount
                );

        if (remainingAmount.compareTo(
                BigDecimal.ZERO) <= 0) {

            if (invoice.getStatus() != InvoiceStatus.PAID) {
                invoice.setStatus(InvoiceStatus.PAID);
                invoiceRepository.save(invoice);
            }
            throw new BusinessException(
                    "Hóa đơn đã được thanh toán"
            );
        }

        String transferContent =
                "TT " + invoice.getInvoiceCode();

        String qrCode =
                vietQRService.generateQrUrl(
                        remainingAmount,
                        transferContent
                );

        QrPaymentResponse dto =
                new QrPaymentResponse();

        dto.setInvoiceId(
                invoice.getId()
        );

        dto.setInvoiceCode(
                invoice.getInvoiceCode()
        );

        dto.setTotalAmount(
                invoice.getTotalAmount()
        );

        dto.setPaidAmount(
                paidAmount
        );

        dto.setRemainingAmount(
                remainingAmount
        );

        dto.setBankCode(
                bankCode
        );

        dto.setAccountNumber(
                accountNumber
        );

        dto.setAccountName(
                accountName
        );

        dto.setTransferContent(
                transferContent
        );

        dto.setQrCode(
                qrCode
        );

        return dto;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public PaymentDTO confirmPayment(ConfirmPaymentDTO dto) throws BadRequestException {

        Invoice invoice = invoiceRepository
                .findById(dto.getInvoiceId())
                .orElseThrow(() ->
                        new BadRequestException("Không tìm thấy hóa đơn")
                );

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new BadRequestException(
                    "Hóa đơn đã được thanh toán"
            );
        }

        // 3. Kiểm tra số tiền
        if (dto.getAmount() == null ||
                dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new BadRequestException(
                    "Số tiền thanh toán không hợp lệ"
            );
        }

        // 4. Tính số tiền đã thanh toán trước đó
        BigDecimal paidAmount =
                calculatePaidAmount(invoice.getId());

        // 5. Tính số tiền còn lại
        BigDecimal remainingAmount =
                invoice.getTotalAmount()
                        .subtract(paidAmount);

        if (dto.getAmount().compareTo(remainingAmount) > 0) {
            throw new BadRequestException(
                    "Số tiền thanh toán vượt quá số tiền còn lại"
            );
        }

        Payment payment = new Payment();

        payment.setInvoice(invoice);
        payment.setAmount(dto.getAmount());
        payment.setTransactionCode(dto.getTransactionCode());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());

        paymentRepository.save(payment);

        BigDecimal newPaidAmount =
                paidAmount.add(dto.getAmount());

        if (newPaidAmount.compareTo(invoice.getTotalAmount()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);

        return paymentMapper.toDto(payment);
    }

    @Transactional
    @Override
    public InvoiceDTO update(Long id, InvoiceDTO dto) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy hóa đơn"));

        invoiceMapper.updateToInvoiceEntity(invoice, dto);

        BigDecimal total = java.util.stream.Stream.of(
                invoice.getServiceFee(),
                invoice.getElectricityFee(),
                invoice.getWaterFee(),
                invoice.getParkingFee(),
                invoice.getFacilityFee(),
                invoice.getOtherFee()
        ).filter(java.util.Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        invoice.setTotalAmount(total);

        return invoiceMapper.toDto(invoiceRepository.save(invoice));
    }

    @Override
    public BigDecimal calculateFacilityFee(Long apartmentId, String billingMonth) {
        if (apartmentId == null) {
            return BigDecimal.ZERO;
        }

        LocalDate monthDate;
        try {
            if (billingMonth != null && !billingMonth.isBlank()) {
                String cleanMonth = billingMonth.trim();
                if (cleanMonth.length() == 7) {
                    monthDate = LocalDate.parse(cleanMonth + "-01");
                } else if (cleanMonth.contains("/")) {
                    String[] parts = cleanMonth.split("/");
                    if (parts.length >= 2) {
                        monthDate = LocalDate.of(Integer.parseInt(parts[1]), Integer.parseInt(parts[0]), 1);
                    } else {
                        monthDate = LocalDate.now();
                    }
                } else {
                    monthDate = LocalDate.parse(cleanMonth);
                }
            } else {
                monthDate = LocalDate.now();
            }
        } catch (Exception e) {
            monthDate = LocalDate.now();
        }

        LocalDate startDate = monthDate.withDayOfMonth(1);
        LocalDate endDate = monthDate.withDayOfMonth(monthDate.lengthOfMonth());

        BigDecimal fee = facilityBookingRepository.calculateTotalFacilityFeeByApartmentAndMonth(
                apartmentId, startDate, endDate
        );
        return fee != null ? fee : BigDecimal.ZERO;
    }

    private String generateInvoiceCode(
            Long apartmentId,
            LocalDate billingMonth) {

        return "INV-"
                + billingMonth.getYear()
                + String.format(
                    "%02d",
                    billingMonth.getMonthValue()
                )
                + "-"
                + apartmentId;
    }
}
