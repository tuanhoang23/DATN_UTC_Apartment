package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.BatchInvoiceRequestDTO;
import com.utc.smartapartment.dto.ConfirmPaymentDTO;
import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.dto.respone.BatchInvoiceResponseDTO;
import com.utc.smartapartment.dto.respone.InvoiceResponeDTO;
import com.utc.smartapartment.dto.respone.QrPaymentResponse;
import com.utc.smartapartment.entity.Invoice;
import org.apache.coyote.BadRequestException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iInvoiceService {
    List<InvoiceResponeDTO> findAll();
    Optional<Invoice> findById(Long id);
    Optional<Invoice> findByInvoiceCode(String code);
    List<InvoiceDTO> findByApartmentId(Long apartmentId);
    List<Invoice> findByBillingMonth(LocalDate billingMonth);
    InvoiceDTO save(InvoiceDTO invoice);
    InvoiceDTO update(Long id, InvoiceDTO invoice);
    void deleteById(Long id);
    List<InvoiceDTO> findUnpaidInvoices();
    BigDecimal calculatePaidAmount(Long invoiceId);
    BigDecimal calculateRemainingAmount(Invoice invoice, BigDecimal paidAmount);
    QrPaymentResponse generatePaymentQR(Long invoiceId);
    PaymentDTO confirmPayment(ConfirmPaymentDTO confirm) throws BadRequestException;
    BatchInvoiceResponseDTO generateBatchInvoices(BatchInvoiceRequestDTO request);
    BatchInvoiceResponseDTO autoGenerateMonthlyInvoices(LocalDate targetMonth);
    BigDecimal calculateFacilityFee(Long apartmentId, String billingMonth);
}
