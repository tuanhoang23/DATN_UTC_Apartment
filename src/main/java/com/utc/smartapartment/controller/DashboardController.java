package com.utc.smartapartment.controller;

import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.DashboardOverviewDTO;
import com.utc.smartapartment.service.iDashboardService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/dashboard")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DashboardController {

    iDashboardService dashboardService;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<DashboardOverviewDTO>> getOverview() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy số liệu tổng quan hệ thống thành công",
                        dashboardService.getOverview()
                )
        );
    }
}
