package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO cho bảng `payments`.
 */
@Getter
@Setter
@NoArgsConstructor
public class PaymentDTO {
    private Long id;
    private Long invoiceId;
    private BigDecimal amount;
    private String paymentMethod;
    private String transactionCode;
    private String status;
    private LocalDateTime paidAt;
}
