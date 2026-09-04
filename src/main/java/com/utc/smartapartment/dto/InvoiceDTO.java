package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class InvoiceDTO {
    private Long id;
    private Long apartmentId;
    private String invoiceCode;
    private LocalDate billingMonth;
    private BigDecimal serviceFee;
    private BigDecimal electricityFee;
    private BigDecimal waterFee;
    private BigDecimal parkingFee;
    private BigDecimal otherFee;
    private BigDecimal totalAmount;
    private LocalDate dueDate;
    private String status;
    private LocalDateTime createdAt;
}
