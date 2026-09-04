package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * DTO cho bảng `vehicles`.
 */
@Getter
@Setter
@NoArgsConstructor
public class VehicleDTO {
    private Long id;
    private Long residentId;
    private String licensePlate;
    private String vehicleType;
    private String brand;
    private String color;
    private String status;
    private LocalDateTime registeredAt;
}
