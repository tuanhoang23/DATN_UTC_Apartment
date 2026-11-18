package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ExtraFeeDTO;
import com.utc.smartapartment.service.iExtraFeeService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1/extra-fee")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ExtraFeeController {

    iExtraFeeService extraFeeService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<ExtraFeeDTO>> create(@RequestBody ExtraFeeDTO dto) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo khoản chi phí phát sinh thành công",
                        extraFeeService.create(dto)
                )
        );
    }

    @GetMapping("/apartment/{id}/pending")
    public ResponseEntity<ApiResponse<List<ExtraFeeDTO>>> getPending(
            @PathVariable Long id,
            @RequestParam(required = false) String month) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách chi phí phát sinh chờ thu thành công",
                        extraFeeService.getPendingByApartment(id, month)
                )
        );
    }

    @GetMapping("/apartment/{id}/pending-total")
    public ResponseEntity<ApiResponse<BigDecimal>> getPendingTotal(
            @PathVariable Long id,
            @RequestParam(required = false) String month) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy tổng chi phí phát sinh chờ thu thành công",
                        extraFeeService.calculatePendingFee(id, month)
                )
        );
    }

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<ApiResponse<List<ExtraFeeDTO>>> getByInvoiceId(@PathVariable Long invoiceId) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy chi phí phát sinh theo hóa đơn thành công",
                        extraFeeService.getByInvoiceId(invoiceId)
                )
        );
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<ApiResponse<String>> cancel(@PathVariable Long id) {
        extraFeeService.cancel(id);
        return ResponseEntity.ok(
                new ApiResponse<>("Hủy khoản chi phí phát sinh thành công", null)
        );
    }
}
