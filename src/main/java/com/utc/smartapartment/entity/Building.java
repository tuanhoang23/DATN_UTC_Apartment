package com.utc.smartapartment.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "buildings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Building {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "building_code", nullable = false, unique = true, length = 20)
    private String buildingCode;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(name = "number_of_floors")
    private Integer numberOfFloors;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public void incrementNumberOfFloors() {
        this.numberOfFloors = (this.numberOfFloors == null ? 0 : this.numberOfFloors) + 1;
    }
    public void reduceNumberOfFloors() {
        if (this.numberOfFloors != null && this.numberOfFloors > 0) {
            this.numberOfFloors--;
        } else {
            this.numberOfFloors = 0;
        }
    }
}
