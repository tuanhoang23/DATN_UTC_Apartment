package com.utc.smartapartment.dto.respone;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QrPaymentResponse {
     Long invoiceId;
     String invoiceCode;
     BigDecimal totalAmount;
     BigDecimal paidAmount;
     BigDecimal remainingAmount;
     String bankCode;
     String accountNumber;
     String accountName;
     String transferContent;
     String qrCode;
}
