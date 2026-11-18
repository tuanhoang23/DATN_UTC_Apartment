package com.utc.smartapartment.dto.respone;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BatchInvoiceResponseDTO {
    LocalDate billingMonth;
    int totalApartments;
    int successCount;
    int skippedCount;
    int failedCount;

    @Builder.Default
    List<BatchInvoiceItemResultDTO> details = new ArrayList<>();

    @Builder.Default
    List<String> errors = new ArrayList<>();
}
