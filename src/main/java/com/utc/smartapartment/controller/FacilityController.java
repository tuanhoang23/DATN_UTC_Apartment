package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.FacilityBookingDTO;
import com.utc.smartapartment.entity.Facility;
import com.utc.smartapartment.service.iFacilityBookingService;
import com.utc.smartapartment.service.iFacilityService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/facility")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FacilityController {

    iFacilityService facilityService;
    iFacilityBookingService facilityBookingService;


    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<List<Facility>>> getAllFacilities() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách tiện ích thành công",
                        facilityService.findAll()
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Facility>> getFacilityDetail(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy chi tiết tiện ích thành công",
                        facilityService.findById(id)
                )
        );
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Facility>> createFacility(@RequestBody Facility facility) {
        Facility saved = facilityService.create(facility);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        "Tạo mới tiện ích thành công",
                        saved
                )
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<Facility>> updateFacility(@PathVariable Long id, @RequestBody Facility facility) {
        Facility updated = facilityService.update(id, facility);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Cập nhật tiện ích thành công",
                        updated
                )
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<String>> deleteFacility(@PathVariable Long id) {
        facilityService.deleteById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa tiện ích thành công",
                        "Đã xóa tiện ích ID: " + id
                )
        );
    }


    @GetMapping("/bookings/my-bookings")
    public ResponseEntity<ApiResponse<List<FacilityBookingDTO>>> getMyBookings() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách đặt chỗ của bạn thành công",
                        facilityBookingService.getMyBookings()
                )
        );
    }

    @PostMapping("/bookings/create")
    public ResponseEntity<ApiResponse<FacilityBookingDTO>> createBooking(@RequestBody FacilityBookingDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        "Đặt chỗ tiện ích thành công",
                        facilityBookingService.createBooking(dto)
                )
        );
    }

    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<ApiResponse<String>> cancelBooking(@PathVariable Long id) {
        facilityBookingService.cancelBooking(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Hủy đơn đặt chỗ tiện ích thành công",
                        "Đã hủy đặt chỗ ID: " + id
                )
        );
    }

    @GetMapping("/bookings/all")
    public ResponseEntity<ApiResponse<List<FacilityBookingDTO>>> getAllBookings() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy toàn bộ danh sách đặt chỗ thành công",
                        facilityBookingService.getAllBookings()
                )
        );
    }

    @PutMapping("/bookings/{id}/status")
    public ResponseEntity<ApiResponse<String>> changeBookingStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        facilityBookingService.changeBookingStatus(id, status);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Cập nhật trạng thái đặt chỗ thành công",
                        "Trạng thái mới: " + status
                )
        );
    }

    @GetMapping("/bookings/busy-slots")
    public ResponseEntity<ApiResponse<List<FacilityBookingDTO>>> getBusySlots(
            @RequestParam Long facilityId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách khung giờ đã đặt thành công",
                        facilityBookingService.getBusySlots(facilityId, date)
                )
        );
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<ApiResponse<String>> deleteBooking(@PathVariable Long id) {
        facilityBookingService.deleteById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa đơn đặt chỗ thành công",
                        "Đã xóa đơn đặt chỗ ID: " + id
                )
        );
    }
}
