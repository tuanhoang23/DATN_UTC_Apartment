package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Invoice;
import com.utc.smartapartment.repository.InvoiceRepository;
import com.utc.smartapartment.service.iInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements iInvoiceService {
    private final InvoiceRepository repository;

    @Override
    public List<Invoice> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Invoice> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Invoice> findByInvoiceCode(String code) {
        return repository.findByInvoiceCode(code);
    }

    @Override
    public List<Invoice> findByApartmentId(Long apartmentId) {
        return repository.findByApartmentId(apartmentId);
    }

    @Override
    public List<Invoice> findByBillingMonth(LocalDate billingMonth) {
        return repository.findByBillingMonth(billingMonth);
    }

    @Override
    public Invoice save(Invoice invoice) {
        return repository.save(invoice);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
