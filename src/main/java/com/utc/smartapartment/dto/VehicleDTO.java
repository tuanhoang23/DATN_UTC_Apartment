package com.utc.smartapartment.dto;

import com.utc.smartapartment.Enum.VehicleStatus;
import com.utc.smartapartment.Enum.VehicleType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class VehicleDTO {
    private Long id;
    private Long residentId;
    private String residentName;
    private String residentPhone;
    private Long apartmentId;
    private String apartmentCode;
    private String licensePlate;
    private VehicleType vehicleType;
    private String brand;
    private String color;
    private VehicleStatus status;
    private LocalDateTime registeredAt;
}
