package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Payment;
import java.util.List;
import java.util.Optional;

public interface iPaymentService {
    List<Payment> findAll();
    Optional<Payment> findById(Long id);
    List<Payment> findByInvoiceId(Long invoiceId);
    Payment save(Payment payment);
    void deleteById(Long id);
}