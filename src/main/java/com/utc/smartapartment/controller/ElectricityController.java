package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.service.iElectricityRecordService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/v1/electricity")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ElectricityController {

    iElectricityRecordService electricityRecordService;

    @PostMapping("/add-record")
    ResponseEntity<ApiResponse<ElectricityRecordDTO>> addRecord(@RequestBody ElectricityRecordDTO electricityRecord ) {
       return  ResponseEntity.ok(
               new ApiResponse<>(
                       "thêm hóa đơn điện thành công",
                       electricityRecordService.save(electricityRecord)
               )
       );
    }

    @GetMapping("/get-records")
    ResponseEntity<ApiResponse<List<ElectricityRecordDTO>>> getRecord() {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        null,
                        electricityRecordService.findAll()

                )
        );
    }

    @GetMapping("/get-records/{id}")
    ResponseEntity<ApiResponse<ElectricityRecordDTO>> getOneRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        null,
                        electricityRecordService.findById(id)

                )
        );
    }

    @GetMapping("/get-records/apartment/{id}")
    ResponseEntity<ApiResponse<List<ElectricityRecordDTO>>> getApartmentRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn điện của căn hộ thành công",
                        electricityRecordService.findByApartmentId(id)

                )
        );
    }

    @GetMapping("get-records/by-month")
    public ResponseEntity<ApiResponse<List<ElectricityRecordDTO>>> getByMonth(
            @RequestParam LocalDate readingMonth) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách điện theo tháng thành công",
                        electricityRecordService.findByReadingMonth(readingMonth)
                )
        );
    }

    @GetMapping("get-records/by-month/{id}")
    public ResponseEntity<ApiResponse<ElectricityRecordDTO>> getOneRecordByMonthForApartment(@PathVariable Long id,
            @RequestParam LocalDate readingMonth) {

        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy hóa đơn điện theo tháng thành công",
                        electricityRecordService.findByApartmentIdAndReadingMonth(id,readingMonth)
                )
        );
    }



}
