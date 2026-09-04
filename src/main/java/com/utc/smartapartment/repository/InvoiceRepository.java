package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceCode(String invoiceCode);
    List<Invoice> findByApartmentId(Long apartmentId);
    List<Invoice> findByBillingMonth(LocalDate billingMonth);
}