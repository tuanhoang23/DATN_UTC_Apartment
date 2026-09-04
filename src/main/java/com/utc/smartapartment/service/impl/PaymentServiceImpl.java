package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Payment;
import com.utc.smartapartment.repository.PaymentRepository;
import com.utc.smartapartment.service.iPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements iPaymentService {
    private final PaymentRepository repository;

    @Override
    public List<Payment> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Payment> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Payment> findByInvoiceId(Long invoiceId) {
        // Assuming a method exists in repository; if not, implement custom query.
        return repository.findAll().stream()
                .filter(p -> p.getInvoice() != null && p.getInvoice().getId().equals(invoiceId))
                .toList();
    }

    @Override
    public Payment save(Payment payment) {
        return repository.save(payment);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
