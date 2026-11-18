package com.utc.smartapartment.dto.respone;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BatchInvoiceItemResultDTO {
    Long apartmentId;
    String apartmentCode;
    Long invoiceId;
    String invoiceCode;
    BigDecimal totalAmount;
    String status; // CREATED, UPDATED, SKIPPED, FAILED
    String message;
}
