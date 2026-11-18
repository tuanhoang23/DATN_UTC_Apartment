package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.ExtraFee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExtraFeeRepository extends JpaRepository<ExtraFee, Long> {

    List<ExtraFee> findByApartmentIdAndStatus(Long apartmentId, String status);

    List<ExtraFee> findByInvoiceId(Long invoiceId);

    @Query("""
        SELECT COALESCE(SUM(ef.amount), 0)
        FROM ExtraFee ef
        WHERE ef.apartment.id = :apartmentId
          AND ef.status = 'PENDING'
          AND (ef.billingMonth IS NULL OR ef.billingMonth BETWEEN :startDate AND :endDate)
    """)
    BigDecimal calculateTotalPendingFee(
            @Param("apartmentId") Long apartmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
        SELECT ef
        FROM ExtraFee ef
        WHERE ef.apartment.id = :apartmentId
          AND ef.status = 'PENDING'
          AND (ef.billingMonth IS NULL OR ef.billingMonth BETWEEN :startDate AND :endDate)
        ORDER BY ef.createdAt ASC
    """)
    List<ExtraFee> findPendingFees(
            @Param("apartmentId") Long apartmentId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
