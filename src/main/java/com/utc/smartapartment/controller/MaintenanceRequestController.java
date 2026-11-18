package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.Enum.MaintenancePriority;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import com.utc.smartapartment.dto.MaintenanceRequestDTO;
import com.utc.smartapartment.service.iMaintenanceRequestService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/maintenance")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class MaintenanceRequestController {

    iMaintenanceRequestService maintenanceRequestService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> create(
            @RequestBody MaintenanceRequestDTO dto
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo yêu cầu sửa chữa thành công",
                        maintenanceRequestService.create(dto)
                )
        );
    }

    @GetMapping("/my-requests")
    public ResponseEntity<ApiResponse<List<MaintenanceRequestDTO>>> getMyRequests() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy tất cả yêu cầu sửa chữa thành công",
                        maintenanceRequestService.getMyRequests()
                )
        );
    }
    @GetMapping("/get-detail/{id}")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> getMyRequestsDetail(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy chi tiết yêu cầu sửa chữa thành công",
                        maintenanceRequestService.getDetail(id)
                )
        );
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> cancel(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Hủy yêu cầu sửa chữa thành công",
                        maintenanceRequestService.cancel(id)
                )
        );
    }
    @GetMapping("/get-all")
    public ResponseEntity<ApiResponse<List<MaintenanceRequestDTO>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách yêu cầu sửa chữa thành công",
                        maintenanceRequestService.getAll()
                )
        );
    }

    @GetMapping("/get-all-priority")
    public ResponseEntity<ApiResponse<List<MaintenanceRequestDTO>>> getAllByPriority(@RequestParam MaintenancePriority priority) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách yêu cầu sửa chữa thành công",
                        maintenanceRequestService.filterByPriority(priority)
                )
        );
    }
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<List<MaintenanceRequestDTO>>> getByStatus(
            @RequestParam MaintenanceStatus status
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách yêu cầu thành công",
                        maintenanceRequestService.getByStatus(status)
                )
        );
    }
    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> approve(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tiếp nhận yêu cầu sửa chữa thành công",
                        maintenanceRequestService.approve(id)
                )
        );
    }
    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> reject(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Từ chối yêu cầu sửa chữa thành công",
                        maintenanceRequestService.reject(id)
                )
        );
    }
    @PutMapping("/{id}/start")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> startProgress(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Bắt đầu xử lý yêu cầu sửa chữa",
                        maintenanceRequestService.startProgress(id)
                )
        );
    }
    @PutMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<MaintenanceRequestDTO>> complete(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Hoàn thành yêu cầu sửa chữa",
                        maintenanceRequestService.complete(id)
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        maintenanceRequestService.delete(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa yêu cầu sửa chữa thành công",
                        "Đã xóa yêu cầu ID: " + id
                )
        );
    }
}
