package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.service.iVisitorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/visitors")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class VisitorController {

    iVisitorService visitorService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<VisitorDTO>> create(
            @RequestBody VisitorDTO dto
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Tạo khách thành công",
                        visitorService.create(dto)
                )
        );
    }

    @GetMapping("/get/{id}")
    public ResponseEntity<ApiResponse<VisitorDTO>> getDetail(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy thông tin khách thành công",
                        visitorService.getDetail(id)
                )
        );
    }

    @GetMapping("/get-all")
    public ResponseEntity<ApiResponse<List<VisitorDTO>>> getAll() {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách khách thành công",
                        visitorService.getAll()
                )
        );
    }

//    @GetMapping("/get-my-visitor")
//    public ResponseEntity<ApiResponse<List<VisitorDTO>>> getMyVisitor() {
//        return ResponseEntity.ok(
//                new ApiResponse<>(
//                        "Lấy danh sách khách thành công",
//                        visitorService.getMyVisitors()
//                )
//        );
//    }

    @PutMapping("/udpate/{id}")
    public ResponseEntity<ApiResponse<VisitorDTO>> update(
            @PathVariable Long id,
            @RequestBody VisitorDTO dto
    ) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Cập nhật khách thành công",
                        visitorService.update(id, dto)
                )
        );
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long id
    ) {
        visitorService.delete(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa khách thành công",
                        null
                )
        );
    }
}
