package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.Enum.VehicleStatus;
import com.utc.smartapartment.Enum.VehicleType;
import com.utc.smartapartment.dto.VehicleDTO;
import com.utc.smartapartment.service.iVehicleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/v1/vehicle")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VehicleController {

    iVehicleService vehicleService;


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<VehicleDTO>> registerVehicle(@RequestBody VehicleDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        "Đăng ký phương tiện thành công",
                        vehicleService.registerVehicle(dto)
                ));
    }


    @PostMapping("/admin-create")
    public ResponseEntity<ApiResponse<VehicleDTO>> createByAdmin(@RequestBody VehicleDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        "Thêm mới phương tiện thành công",
                        vehicleService.createByAdmin(dto)
                ));
    }

    @GetMapping("/my-vehicles")
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getMyVehicles() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách phương tiện cá nhân thành công",
                        vehicleService.getMyVehicles()
                )
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleDTO>> getDetail(@PathVariable Long id) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy chi tiết phương tiện thành công",
                        vehicleService.getById(id)
                )
        );
    }


    @GetMapping("/apartment/{apartmentId}")
    public ResponseEntity<ApiResponse<List<VehicleDTO>>> getByApartmentId(@PathVariable Long apartmentId) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách phương tiện theo căn hộ thành công",
                        vehicleService.getByApartmentId(apartmentId)
                )
        );
    }


    @GetMapping("/getAll")
    public ResponseEntity<ApiResponse<Page<VehicleDTO>>> getAllVehicles(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VehicleType vehicleType,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) Long apartmentId,
            @PageableDefault(
                    page = 0,
                    size = 100,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách phương tiện thành công",
                        vehicleService.getAllVehicles(keyword, vehicleType, status, apartmentId, pageable)
                )
        );
    }


    @PutMapping("/update/{id}")
    public ResponseEntity<ApiResponse<VehicleDTO>> update(
            @PathVariable Long id,
            @RequestBody VehicleDTO dto
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Cập nhật phương tiện thành công",
                        vehicleService.update(id, dto)
                )
        );
    }


    @PutMapping("/status/{id}")
    public ResponseEntity<ApiResponse<String>> changeStatus(
            @PathVariable Long id,
            @RequestParam VehicleStatus status
    ) {
        vehicleService.changeStatus(id, status);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Cập nhật trạng thái phương tiện thành công",
                        null
                )
        );
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa phương tiện thành công",
                        null
                )
        );
    }

    @GetMapping("/parking-fee/{apartmentId}")
    public ResponseEntity<ApiResponse<BigDecimal>> calculateMonthlyParkingFee(@PathVariable Long apartmentId) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tính tổng phí gửi xe căn hộ thành công",
                        vehicleService.calculateMonthlyParkingFee(apartmentId)
                )
        );
    }
}
