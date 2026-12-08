package com.utc.smartapartment.dto.respone;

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
public class InvoiceResponeDTO {
    Long id;
    String invoiceCode;
    Long apartmentId;
    String apartmentCode;
    String buildingName;
    String residentName;
    String phone;
    LocalDate billingMonth;
    LocalDate dueDate;
    BigDecimal serviceFee;
    BigDecimal parkingFee;
    BigDecimal electricityFee;
    BigDecimal waterFee;
    BigDecimal facilityFee;
    BigDecimal otherFee;
    BigDecimal totalAmount;
    BigDecimal paidAmount;
    BigDecimal remainingAmount;
    String status;
    String paymentMethod;
    LocalDateTime paidAt;
}
