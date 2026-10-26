package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FloorDTO {
     Long id;
     Long buildingId;
     Integer floorNumber;
     String description;
     Long totalApartments;
}
