package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.service.iElectricityRecordService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/electricity")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ElectricityController {

    iElectricityRecordService electricityRecorService;

    @PostMapping("/add-record")
    ResponseEntity<ApiResponse<ElectricityRecordDTO>> addRecord(@RequestBody ElectricityRecordDTO electricityRecord ) {
       return  ResponseEntity.ok(
               new ApiResponse<>(
                       "thêm hóa đơn điện thành công",
                       electricityRecorService.save(electricityRecord)
               )
       );
    }

    @GetMapping("/get-records")
    ResponseEntity<ApiResponse<List<ElectricityRecordDTO>>> getRecord() {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        null,
                        electricityRecorService.findAll()

                )
        );
    }

    @GetMapping("/get-records/{id}")
    ResponseEntity<ApiResponse<ElectricityRecordDTO>> getOneRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        null,
                        electricityRecorService.findById(id)

                )
        );
    }

    @GetMapping("/get-records/apartment/{id}")
    ResponseEntity<ApiResponse<List<ElectricityRecordDTO>>> getApartmentRecord(@PathVariable Long id) {
        return  ResponseEntity.ok(
                new ApiResponse<>(
                        null,
                        electricityRecorService.findByApartmentId(id)

                )
        );
    }



}
