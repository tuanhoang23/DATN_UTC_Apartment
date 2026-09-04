package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApartmentDTO {
    private Long floorId; // FK to Floor
    private String apartmentCode;
    private BigDecimal area;
    private Integer numberOfRooms;
    private String status;
    private String description;
    private LocalDateTime createdAt;
    private Long id;
}
