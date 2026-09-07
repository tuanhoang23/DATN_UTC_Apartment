package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApartmentOwnerDTO {
    Long id;
    Long apartmentId;
    Long residentId;
    LocalDate startDate;
    LocalDate endDate;
    String status;
    LocalDateTime createdAt;
}
