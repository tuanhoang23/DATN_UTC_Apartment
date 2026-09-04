package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * DTO cho bảng `facilities`.
 */
@Getter
@Setter
@NoArgsConstructor
public class FacilityDTO {
    private Long id;
    private String name;
    private String description;
    private String location;
    private Integer capacity;
    private BigDecimal fee;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private String status;
    private LocalDateTime createdAt;
}
