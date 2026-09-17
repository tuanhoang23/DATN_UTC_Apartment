package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WaterRecordDTO {
     Long id;
     Long apartmentId;
     LocalDate readingMonth;
     BigDecimal previousReading;
     BigDecimal currentReading;
     BigDecimal consumption;
     BigDecimal unitPrice;
     BigDecimal totalAmount;
     LocalDateTime createdAt;
}
