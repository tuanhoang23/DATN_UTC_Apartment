package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ConfirmPaymentDTO;
import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.dto.respone.QrPaymentResponse;
import com.utc.smartapartment.service.iInvoiceService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/invoice")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class InvoiceController {

    iInvoiceService invoiceService;

    @PostMapping("create")
    public ResponseEntity<ApiResponse<InvoiceDTO>> createInvoice(
            @RequestBody InvoiceDTO invoice) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo hóa đơn tháng thành công",
                        invoiceService.save(invoice)
                )
        );
    }

    @GetMapping("/get-invoice")
    ResponseEntity<ApiResponse<List<InvoiceDTO>>> getRecord() {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy toàn bộ hóa đơn nước thành công",
                        invoiceService.findAll()

                )
        );
    }
    @GetMapping("/get-records/apartment/{id}")
    ResponseEntity<ApiResponse<List<InvoiceDTO>>> getApartmentRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn nước của căn hộ thành công",
                        invoiceService.findByApartmentId(id)

                )
        );
    }
    @GetMapping("/unpaid")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> findUnpaidInvoices() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách hóa đơn chưa thanh toán thành công",
                        invoiceService.findUnpaidInvoices()
                )
        );
    }

    @GetMapping("/payment-qr/{id}")
    public ResponseEntity<ApiResponse<QrPaymentResponse>>
    generatePaymentQR(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo mã QR thanh toán thành công",
                        invoiceService.generatePaymentQR(id)
                )
        );
    }

    @PostMapping("/confirm")
    public ResponseEntity<ApiResponse<PaymentDTO>> confirmPayment(@RequestBody ConfirmPaymentDTO dto)
            throws BadRequestException {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xác nhận thanh toán thành công",
                        invoiceService.confirmPayment(dto)
                )
        );
    }

}
