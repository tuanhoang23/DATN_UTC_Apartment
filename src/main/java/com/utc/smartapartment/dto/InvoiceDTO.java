package com.utc.smartapartment.dto;

import com.utc.smartapartment.Enum.InvoiceStatus;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceDTO {
     Long id;
     Long apartmentId;
     String invoiceCode;
     LocalDate billingMonth;
     BigDecimal serviceFee;
     BigDecimal electricityFee;
     BigDecimal waterFee;
     BigDecimal parkingFee;
     BigDecimal otherFee;
     BigDecimal totalAmount;
     LocalDate dueDate;
     InvoiceStatus status;
     LocalDateTime createdAt;
//     Long apartmentId;
//     LocalDate billingMonth;
//     BigDecimal serviceFee;
//     BigDecimal parkingFee;
//     BigDecimal otherFee;
//     LocalDate dueDate;
}
