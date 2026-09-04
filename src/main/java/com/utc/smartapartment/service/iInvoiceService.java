package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Invoice;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iInvoiceService {
    List<Invoice> findAll();
    Optional<Invoice> findById(Long id);
    Optional<Invoice> findByInvoiceCode(String code);
    List<Invoice> findByApartmentId(Long apartmentId);
    List<Invoice> findByBillingMonth(LocalDate billingMonth);
    Invoice save(Invoice invoice);
    void deleteById(Long id);
}