package com.utc.smartapartment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity tương ứng bảng 'visitor_registrations'.
 * PK: id (BIGINT AUTO_INCREMENT)
 * FK: visitor_id -> visitors(id), apartment_id -> apartments(id), registered_by -> users(id)
 * Quan hệ JPA: @ManyToOne Visitor (LAZY), @ManyToOne Apartment (LAZY), @ManyToOne Users (LAZY)
 */
@Entity
@Table(name = "visitor_registrations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VisitorRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visitor_id", nullable = false)
    private Visitor visitor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registered_by", nullable = false)
    private Users registeredBy;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "expected_check_in")
    private LocalDateTime expectedCheckIn;

    @Column(name = "expected_check_out")
    private LocalDateTime expectedCheckOut;

    @Column(name = "actual_check_in")
    private LocalDateTime actualCheckIn;

    @Column(name = "actual_check_out")
    private LocalDateTime actualCheckOut;

    @Column(name = "access_code", unique = true, length = 50)
    private String accessCode;

    @Column(length = 20)
    private String status = "REGISTERED";

    @Column(length = 255)
    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
