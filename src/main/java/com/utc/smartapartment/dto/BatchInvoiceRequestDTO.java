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
public class BatchInvoiceRequestDTO {

    LocalDate billingMonth;
    Long buildingId;
    BigDecimal serviceFeeRate;
    LocalDate dueDate;
    @Builder.Default
    Boolean overrideExisting = false;
    @Builder.Default
    Boolean skipVacant = false;
}
