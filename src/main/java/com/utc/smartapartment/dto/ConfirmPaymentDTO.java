package com.utc.smartapartment.dto;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfirmPaymentDTO {

     Long invoiceId;
     BigDecimal amount;
     String transactionCode;
     String  paymentMethod;
}
