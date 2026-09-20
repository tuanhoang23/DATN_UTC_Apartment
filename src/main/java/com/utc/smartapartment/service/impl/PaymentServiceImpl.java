package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.entity.Payment;
import com.utc.smartapartment.mapper.PaymentMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.InvoiceRepository;
import com.utc.smartapartment.repository.PaymentRepository;
import com.utc.smartapartment.service.iPaymentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class PaymentServiceImpl implements iPaymentService {
    PaymentRepository paymentRepository;
    PaymentMapper paymentMapper;
    InvoiceRepository invoiceRepository;
    ApartmentRepository apartmentRepository;

    @Override
    public List<PaymentDTO> findAll() {

        List<Payment> payments = paymentRepository.findAll();

        return payments.stream().map(paymentMapper::toDto).toList() ;
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return paymentRepository.findById(id);
    }

    @Override
    public List<Payment> findByInvoiceId(Long invoiceId) {
        // Assuming a method exists in repository; if not, implement custom query.
        return paymentRepository.findAll().stream()
                .filter(p -> p.getInvoice() != null && p.getInvoice().getId().equals(invoiceId))
                .toList();
    }

    @Override
    public Payment save(Payment payment) {
        return paymentRepository.save(payment);
    }

    @Override
    public void deleteById(Long id) {
        paymentRepository.deleteById(id);
    }

    @Override
    public List<PaymentDTO> findPaymentHistoryByApartmentId(Long id) {

        List<Payment> paymentHistories = paymentRepository.findPaymentHistoryByApartmentId(id);

        return paymentHistories.stream().map(paymentMapper::toDto).toList();


    }
}
