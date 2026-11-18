package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MyApartmentDTO {
    Long apartmentId;
    String apartmentCode;
    String buildingName;
    Integer floorNumber;
    BigDecimal area;
    Integer numberOfRooms;
    String status;           // OWNER_OCCUPIED, RENTED, VACANT
    String description;
    String ownershipStatus;  // ACTIVE
    LocalDate startDate;
    String roleType;         // RESIDING (Căn đang ở) hoặc RENTED_OUT (Căn cho thuê)
    boolean isLivingHere;    // true nếu là căn đang ở
    boolean canManage;       // true nếu được can thiệp vào căn hộ
}
