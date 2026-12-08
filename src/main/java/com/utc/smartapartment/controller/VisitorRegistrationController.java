package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.dto.VisitorRegistrationDTO;
import com.utc.smartapartment.service.iVisitorRegistrationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/visitor-registrations")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VisitorRegistrationController {

    iVisitorRegistrationService visitorRegistrationService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<VisitorRegistrationDTO>> create(
            @RequestBody VisitorRegistrationDTO dto
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Đăng ký khách thành công",
                        visitorRegistrationService.create(dto)
                )
        );
    }

    @GetMapping("/my-registrations")
    public ResponseEntity<ApiResponse<List<VisitorRegistrationDTO>>> getMyRegistrations() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách đăng ký khách thành công",
                        visitorRegistrationService.getMyRegistrations()
                )
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<ApiResponse<List<VisitorRegistrationDTO>>> getAll() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy toàn bộ danh sách đăng ký khách thành công",
                        visitorRegistrationService.getAll()
                )
        );
    }

    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<VisitorRegistrationDTO>>> getToday() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách khách hôm nay thành công",
                        visitorRegistrationService.getToday()
                )
        );
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ApiResponse<VisitorRegistrationDTO>> getDetail(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy chi tiết đăng ký khách thành công",
                        visitorRegistrationService.getDetail(id)
                )
        );
    }

    @GetMapping("/by-code/{accessCode}")
    public ResponseEntity<ApiResponse<VisitorRegistrationDTO>> getByAccessCode(
            @PathVariable String accessCode
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tra cứu mã vé thành công",
                        visitorRegistrationService.getByAccessCode(accessCode)
                )
        );
    }

    @GetMapping("/qr/{id}")
    public ResponseEntity<ApiResponse<String>> getQrCode(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy mã QR thành công",
                        visitorRegistrationService.getQrCode(id)
                )
        );
    }

    @PostMapping("/check-in/{accessCode}")
    public ResponseEntity<ApiResponse<VisitorRegistrationDTO>> checkIn(
            @PathVariable String accessCode
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Check-in khách vào tòa nhà thành công",
                        visitorRegistrationService.checkInByAccessCode(accessCode)
                )
        );
    }

    @PostMapping("/check-out/{accessCode}")
    public ResponseEntity<ApiResponse<VisitorRegistrationDTO>> checkOut(
            @PathVariable String accessCode
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Check-out khách rời tòa nhà thành công",
                        visitorRegistrationService.checkOutByAccessCode(accessCode)
                )
        );
    }

    @PutMapping("/cancel/{id}")
    public ResponseEntity<ApiResponse<VisitorRegistrationDTO>> cancel(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Hủy đăng ký khách thành công",
                        visitorRegistrationService.cancel(id)
                )
        );
    }

    @GetMapping("/my-visitors")
    public ResponseEntity<ApiResponse<List<VisitorDTO>>> getMyVisitors() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách khách quen của căn hộ thành công",
                        visitorRegistrationService.getMyVisitors()
                )
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id
    ) {
        visitorRegistrationService.deleteById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa bản ghi đăng ký khách thành công",
                        null
                )
        );
    }
}
