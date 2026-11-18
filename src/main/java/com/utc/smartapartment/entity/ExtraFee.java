package com.utc.smartapartment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "extra_fees")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ExtraFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    Apartment apartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resident_id")
    Resident resident;

    @Column(nullable = false, length = 255)
    String title;

    @Column(name = "fee_type", nullable = false, length = 50)
    String feeType;

    @Column(precision = 15, scale = 2, nullable = false)
    BigDecimal amount;

    @Column(name = "billing_month")
    LocalDate billingMonth;

    @Column(nullable = false, length = 20)
    String status = "PENDING";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    Invoice invoice;

    @Column(length = 255)
    String note;

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "billed_at")
    LocalDateTime billedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = "PENDING";
        }
    }
}
