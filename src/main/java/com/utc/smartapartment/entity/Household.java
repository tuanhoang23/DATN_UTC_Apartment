package com.utc.smartapartment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

/**
 * Entity tương ứng bảng `households`.
 * PK: id (BIGINT AUTO_INCREMENT)
 * FK: apartment_id -> apartments(id)
 * FK: head_resident_id -> residents(id)
 * Unique: apartment_id (mỗi căn hộ chỉ có 1 household)
 */
@Entity
@Table(name = "households", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"apartment_id"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Household {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apartment_id", nullable = false)
    private Apartment apartment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "head_resident_id", nullable = false)
    private Resident headResident;

    @Column(name = "number_of_members", nullable = false)
    private Integer numberOfMembers = 1;

    @Column(length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
