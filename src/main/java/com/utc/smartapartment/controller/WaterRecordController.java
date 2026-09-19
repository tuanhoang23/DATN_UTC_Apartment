package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.service.iWaterRecordService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/water")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class WaterRecordController {

    iWaterRecordService warterRecordService;

    @PostMapping("/add-record")
    ResponseEntity<ApiResponse<WaterRecordDTO>> addRecord(@RequestBody WaterRecordDTO waterRecord ) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "thêm hóa đơn nước thành công",
                        warterRecordService.save(waterRecord)
                )
        );
    }

    @GetMapping("/get-records")
    ResponseEntity<ApiResponse<List<WaterRecordDTO>>> getRecord() {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy toàn bộ hóa đơn nước thành công",
                        warterRecordService.findAll()

                )
        );
    }
    @GetMapping("/get-records/apartment/{id}")
    ResponseEntity<ApiResponse<List<WaterRecordDTO>>> getApartmentRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn nước của căn hộ thành công",
                        warterRecordService.findByApartmentId(id)

                )
        );
    }

    @GetMapping("get-records/by-month")
    public ResponseEntity<ApiResponse<List<WaterRecordDTO>>> getByMonth(
            @RequestParam LocalDate readingMonth) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách điện theo tháng thành công",
                        warterRecordService.findByReadingMonth(readingMonth)
                )
        );
    }

    @GetMapping("get-records/by-month/{id}")
    public ResponseEntity<ApiResponse<WaterRecordDTO>> getOneRecordByMonth(@PathVariable Long id,
                                                                                 @RequestParam LocalDate readingMonth) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn nước theo tháng thành công",
                        warterRecordService.findByApartmentIdAndReadingMonth(id,readingMonth)
                )
        );
    }



}
