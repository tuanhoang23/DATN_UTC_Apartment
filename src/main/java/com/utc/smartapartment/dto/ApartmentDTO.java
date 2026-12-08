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
     Long floorId;
     Integer floorNumber;
     String buildingName;
     String apartmentCode;
     BigDecimal area;
     Integer numberOfRooms;
     String status;
     String description;
     LocalDateTime createdAt;
     Long id;
     String ownerName;
     String ownerPhone;
     Integer memberCount;
}
