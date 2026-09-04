package com.utc.smartapartment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

/**
 * Entity tương ứng bảng `household_members`.
 * PK: id (BIGINT AUTO_INCREMENT)
 * FK: household_id -> households(id)
 * FK: resident_id -> residents(id)
 * Unique: (household_id, resident_id)
 */
@Entity
@Table(name = "household_members", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"household_id", "resident_id"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HouseholdMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resident_id", nullable = false)
    private Resident resident;

    @Column(nullable = false, length = 50)
    private String relationship;

    @Column(name = "is_head")
    private Boolean isHead = Boolean.FALSE;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
