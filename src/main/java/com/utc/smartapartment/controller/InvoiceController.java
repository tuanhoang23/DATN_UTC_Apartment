package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.BatchInvoiceRequestDTO;
import com.utc.smartapartment.dto.ConfirmPaymentDTO;
import com.utc.smartapartment.dto.InvoiceDTO;
import com.utc.smartapartment.dto.PaymentDTO;
import com.utc.smartapartment.dto.respone.BatchInvoiceResponseDTO;
import com.utc.smartapartment.dto.respone.InvoiceResponeDTO;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceController {

    iInvoiceService invoiceService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<InvoiceDTO>> createInvoice(
            @RequestBody InvoiceDTO invoice) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo hóa đơn tháng thành công",
                        invoiceService.save(invoice)
                )
        );
    }

    @PostMapping("/generate-batch")
    public ResponseEntity<ApiResponse<BatchInvoiceResponseDTO>> generateBatchInvoices(
            @RequestBody BatchInvoiceRequestDTO request) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo hóa đơn hàng loạt thành công",
                        invoiceService.generateBatchInvoices(request)
                )
        );
    }

    @GetMapping("/get-invoice")
    ResponseEntity<ApiResponse<List<InvoiceResponeDTO>>> getRecord() {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy toàn bộ hóa đơn thành công",
                        invoiceService.findAll()
                )
        );
    }

    @GetMapping("/get-invoice/apartment/{id}")
    ResponseEntity<ApiResponse<List<InvoiceDTO>>> getApartmentRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn của căn hộ thành công",
                        invoiceService.findByApartmentId(id)
                )
        );
    }

    @GetMapping("/facility-fee/{apartmentId}")
    public ResponseEntity<ApiResponse<java.math.BigDecimal>> getFacilityFee(
            @PathVariable Long apartmentId,
            @RequestParam(required = false) String month) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy tổng phí đặt tiện ích của căn hộ thành công",
                        invoiceService.calculateFacilityFee(apartmentId, month)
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

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<InvoiceDTO>> updateInvoice(
            @PathVariable Long id,
            @RequestBody InvoiceDTO invoice) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Cập nhật hóa đơn thành công",
                        invoiceService.update(id, invoice)
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa hóa đơn thành công",
                        "Đã xóa hóa đơn có ID: " + id
                )
        );
    }
}
