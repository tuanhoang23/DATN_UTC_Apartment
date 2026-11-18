package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.InvoiceStatus;
import com.utc.smartapartment.dto.Projection.InvoiceProjection;
import com.utc.smartapartment.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceCode(String invoiceCode);
    List<Invoice> findByApartmentId(Long apartmentId);
    List<Invoice> findByBillingMonth(LocalDate billingMonth);
    boolean existsByApartmentIdAndBillingMonth(Long apartmentId, LocalDate billingMonth);
    Optional<Invoice> findByApartmentIdAndBillingMonth(Long apartmentId, LocalDate billingMonth);
    List<Invoice> findByStatusIn(List<InvoiceStatus> statuses);
    List<Invoice> findByDueDateBeforeAndStatusIn(LocalDate date, List<InvoiceStatus> statuses);

    @Query(value = """
        SELECT 
            i.id AS id,
            i.invoice_code AS invoiceCode,
            i.apartment_id AS apartmentId,
            a.apartment_code AS apartmentCode,
            b.name AS buildingName,
            COALESCE(r_head.full_name, r_owner.full_name) AS residentName,
            COALESCE(r_head.phone, r_owner.phone) AS phone,
            i.billing_month AS billingMonth,
            i.due_date AS dueDate,
            COALESCE(i.service_fee, 0) AS serviceFee,
            COALESCE(i.parking_fee, 0) AS parkingFee,
            COALESCE(i.electricity_fee, 0) AS electricityFee,
            COALESCE(i.water_fee, 0) AS waterFee,
            COALESCE(i.facility_fee, 0) AS facilityFee,
            COALESCE(i.other_fee, 0) AS otherFee,
            COALESCE(
                i.total_amount, 
                COALESCE(i.service_fee, 0) + COALESCE(i.parking_fee, 0) + COALESCE(i.electricity_fee, 0) + COALESCE(i.water_fee, 0) + COALESCE(i.facility_fee, 0) + COALESCE(i.other_fee, 0)
            ) AS totalAmount,
            i.status AS status,
            p.payment_method AS paymentMethod,
            p.paid_at AS paidAt
        FROM invoices i
        INNER JOIN apartments a ON i.apartment_id = a.id
        INNER JOIN floors f ON a.floor_id = f.id
        INNER JOIN buildings b ON f.building_id = b.id
        LEFT JOIN households hh ON a.id = hh.apartment_id
        LEFT JOIN residents r_head ON hh.head_resident_id = r_head.id
        LEFT JOIN apartment_owners ao ON a.id = ao.apartment_id AND ao.status = 'ACTIVE'
        LEFT JOIN residents r_owner ON ao.resident_id = r_owner.id
        LEFT JOIN (
            SELECT p1.invoice_id, p1.payment_method, p1.paid_at
            FROM payments p1
            INNER JOIN (
                SELECT invoice_id, MAX(id) AS max_id
                FROM payments
                GROUP BY invoice_id
            ) p2 ON p1.id = p2.max_id
        ) p ON i.id = p.invoice_id
        ORDER BY i.billing_month DESC, i.created_at DESC
    """, nativeQuery = true)
    List<InvoiceProjection> findAllInvoiceCustom();

}
