package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.PaymentStatus;
import com.utc.smartapartment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByInvoiceIdAndStatus(
            Long invoiceId,
            PaymentStatus status
    );

    @Query("""
        SELECT p
        FROM Payment p
        JOIN p.invoice i
        WHERE i.apartment.id = :apartmentId
        ORDER BY p.paidAt DESC
    """)
    List<Payment> findPaymentHistoryByApartmentId(
            @Param("apartmentId") Long apartmentId
    );
}