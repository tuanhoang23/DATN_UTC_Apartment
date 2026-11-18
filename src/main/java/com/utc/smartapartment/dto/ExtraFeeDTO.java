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
public class ExtraFeeDTO {
    Long id;
    Long apartmentId;
    String apartmentCode;
    Long residentId;
    String residentName;
    String title;
    String feeType;
    BigDecimal amount;
    LocalDate billingMonth;
    String status;
    Long invoiceId;
    String note;
    LocalDateTime createdAt;
    LocalDateTime billedAt;
}
