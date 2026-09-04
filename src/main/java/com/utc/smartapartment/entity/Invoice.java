package com.utc.smartapartment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity tương ứng bảng 'invoices'.
 * PK: id (BIGINT AUTO_INCREMENT)
 * FK: apartment_id -> apartments(id)
 * Unique: invoice_code, (apartment_id, billing_month)
 * Quan hệ JPA: @ManyToOne Apartment (LAZY)
 */
@Entity
@Table(name = "invoices", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"apartment_id", "billing_month"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @Column(name = "invoice_code", nullable = false, unique = true, length = 30)
    private String invoiceCode;

    @Column(name = "billing_month", nullable = false)
    private LocalDate billingMonth;

    @Column(name = "service_fee", precision = 15, scale = 2)
    private BigDecimal serviceFee = BigDecimal.ZERO;

    @Column(name = "electricity_fee", precision = 15, scale = 2)
    private BigDecimal electricityFee = BigDecimal.ZERO;

    @Column(name = "water_fee", precision = 15, scale = 2)
    private BigDecimal waterFee = BigDecimal.ZERO;

    @Column(name = "parking_fee", precision = 15, scale = 2)
    private BigDecimal parkingFee = BigDecimal.ZERO;

    @Column(name = "other_fee", precision = 15, scale = 2)
    private BigDecimal otherFee = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 15, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(length = 20)
    private String status = "UNPAID";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}