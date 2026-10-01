package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.InvoiceStatus;
import com.utc.smartapartment.Enum.PaymentStatus;
import com.utc.smartapartment.dto.ConfirmPaymentDTO;
import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.dto.respone.QrPaymentResponse;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.mapper.InvoiceMapper;
import com.utc.smartapartment.mapper.PaymentMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iInvoiceService;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class InvoiceServiceImpl implements iInvoiceService {
    InvoiceRepository invoiceRepository;
    ApartmentRepository apartmentRepository;
    ElectricityRecordRepository electricityRecordRepository;
    WaterRecordRepository waterRecordRepository;
    InvoiceMapper invoiceMapper;
    PaymentRepository paymentRepository;
    iVietQrService vietQRService;
    PaymentMapper paymentMapper;

    @NonFinal
    @Value("${vietqr.bank-code}")
    private String bankCode;

    @NonFinal
    @Value("${vietqr.account-number}")
    private String accountNumber;

    @NonFinal
    @Value("${vietqr.account-name}")
    private String accountName;


    @Override
    public List<InvoiceDTO> findAll() {
        List<Invoice> invoices = invoiceRepository.findAll();

        return invoices.stream().map(invoiceMapper::toDto).toList();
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

        LocalDate startDate =invoice.getBillingMonth().withDayOfMonth(1);
        LocalDate endDate = invoice.getBillingMonth().withDayOfMonth(
                invoice.getBillingMonth().getDayOfMonth()
        );
        Long idFindRecord =invoice.getApartmentId();

        ElectricityRecord electricityRecord =
                electricityRecordRepository
                        .findByApartmentIdAndReadingMonthBetween(
                                idFindRecord,
                                startDate,
                                endDate
                        ).orElseThrow(
                                () -> new BusinessException(
                                        "Chưa có bản ghi điện của tháng này"
                                )
                        );

        WaterRecord waterRecord =
                waterRecordRepository
                        .findByApartmentIdAndReadingMonthBetween(
                                idFindRecord,
                                startDate,
                                endDate
                        )
                        .orElseThrow(
                                () -> new BusinessException(
                                        "Chưa có bản ghi nước của tháng này"
                                )
                        );


        BigDecimal electricityFee =
                electricityRecord.getTotalAmount();


        BigDecimal waterFee =
                waterRecord.getTotalAmount();

        BigDecimal serviceFee =
                invoice.getServiceFee() != null
                        ? invoice.getServiceFee()
                        : BigDecimal.ZERO;

        // khi lam chuc nang để xe thì sẽ nâng cấp
        BigDecimal parkingFee =
                invoice.getParkingFee() != null
                        ? invoice.getParkingFee()
                        : BigDecimal.ZERO;

        BigDecimal otherFee =
                invoice.getOtherFee() != null
                        ? invoice.getOtherFee()
                        : BigDecimal.ZERO;

        BigDecimal totalAmount =
                serviceFee
                        .add(electricityFee)
                        .add(waterFee)
                        .add(parkingFee)
                        .add(otherFee);



        Invoice invoiceRecord = new Invoice();
        invoiceRecord.setApartment(apartment);
        invoiceRecord.setBillingMonth(invoice.getBillingMonth());
        invoiceRecord.setServiceFee(serviceFee);
        invoiceRecord.setElectricityFee(electricityFee);
        invoiceRecord.setWaterFee(waterFee);
        invoiceRecord.setParkingFee(parkingFee);
        invoiceRecord.setOtherFee(otherFee);
        invoiceRecord.setTotalAmount(totalAmount);
        invoiceRecord.setDueDate(invoiceRecord.getBillingMonth().plusDays(15));
        invoiceRecord.setStatus(InvoiceStatus.UNPAID);

        invoiceRecord.setInvoiceCode(
                generateInvoiceCode(
                        invoiceRecord.getApartment().getId(),
                        invoiceRecord.getBillingMonth()
                )
        );

        Invoice savedInvoice =
                invoiceRepository.save(invoiceRecord);

        return invoiceMapper.toDto(savedInvoice);
    }

    @PreAuthorize("hasRole('RESIDENT')")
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

        System.out.println("===== PAYMENT DEBUG =====");
        System.out.println("Invoice total: " + invoice.getTotalAmount());
        System.out.println("Paid amount: " + paidAmount);
        System.out.println("Current amount: " + dto.getAmount());
        System.out.println("New paid amount: " + newPaidAmount);
        System.out.println("=========================");
        if (newPaidAmount.compareTo(invoice.getTotalAmount()) >= 0) {

            invoice.setStatus(InvoiceStatus.PAID);

        } else {

            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }
        System.out.println("===== PAYMENT DEBUG =====");
        System.out.println("Invoice total: " + invoice.getTotalAmount());
        System.out.println("Paid amount: " + paidAmount);
        System.out.println("Current amount: " + dto.getAmount());
        System.out.println("New paid amount: " + newPaidAmount);
        System.out.println("=========================");
        invoiceRepository.save(invoice);

        return paymentMapper.toDto(payment);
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