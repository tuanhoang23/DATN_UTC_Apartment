package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * DTO cho bảng `buildings`.
 */
@Getter
@Setter
@NoArgsConstructor
public class BuildingDTO {
    private Long id;
    private String buildingCode;
    private String name;
    private String address;
    private Integer numberOfFloors;
    private String description;
    private LocalDateTime createdAt;
}
