package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.service.iPaymentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/payment")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class PaymentController {

    iPaymentService paymentService;

    @GetMapping("/get-payment")
    ResponseEntity<ApiResponse<List<PaymentDTO>>> getRecord() {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy toàn bộ lịch sử thanh toán thành công",
                        paymentService.findAll()

                )
        );
    }

    @GetMapping("/get-payment/apartment/{id}")
    ResponseEntity<ApiResponse<List<PaymentDTO>>> getApartmentRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn của căn hộ thành công",
                        paymentService.findPaymentHistoryByApartmentId(id)

                )
        );
    }

}
