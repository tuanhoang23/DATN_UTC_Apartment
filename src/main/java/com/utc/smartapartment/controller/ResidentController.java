package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.service.iResidentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/v1/resdident")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ResidentController {

    iResidentService residentService;


    @PostMapping("/add")
    ResponseEntity<ResidentDTO> add(@RequestBody ResidentDTO resident ) throws BadRequestException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(residentService.save(resident));
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<ApiResponse<String>> changeStatus(@PathVariable Long id) {
        residentService.changeStatus(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "đổi status thành công",
                        null
                )
        );
    }

    //them cu dan vao can ho
    @PostMapping("/apartments/{apartmentId}")
    public ResponseEntity<ResidentDTO> addResidentToApartment(@PathVariable Long apartmentId, @RequestBody ResidentDTO resident) throws BadRequestException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(residentService.addToApartment(apartmentId, resident));
    }


    @GetMapping("/get/{id}")
    ResponseEntity<Optional<ResidentDTO>> getOne(@PathVariable("id") Long id ) {
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(residentService.findById(id));
    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<ResidentDTO>> getAllResidents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String residenceType,
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(residentService.getAllResidents(
                keyword,
                status,
                residenceType,
                pageable
        ));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ResidentDTO> update(@PathVariable("id") Long id , @RequestBody ResidentDTO apartmentDTO){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(residentService.updateResident(id,apartmentDTO));
    }

    @DeleteMapping("/{id}") public ResponseEntity<?> remove(@PathVariable("id") Long id) {
        ResidentDTO resident = residentService.deleteById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(Map.of(
                        "message", "Xóa cư dân thành công",
                        "data", resident ));
    }

    // lấy các thành viên trong căn hộ để cho vào màn hình 
    @GetMapping("/apartment/members/{apartmentId}")
    public ResponseEntity<List<ResidentDTO>> getActiveMembersByApartmentId(
            @PathVariable Long apartmentId) {
        return ResponseEntity.ok(
                residentService.getActiveMembersByApartmentId(apartmentId)
        );
    }


    
    // Xóa cư dân khỏi căn hộ
    @DeleteMapping("/apartments/{apartmentId}/members/{residentId}")
    public ResponseEntity<ApiResponse<String>> removeResidentFromApartment(
            @PathVariable Long apartmentId,
            @PathVariable Long residentId) {
        residentService.removeResidentFromApartment(apartmentId, residentId);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa cư dân khỏi căn hộ thành công",
                        null
                )
        );
    }


    @GetMapping("/me")
    public ResponseEntity<ApiResponse<ResidentDTO>> getCurrentResident() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy thông tin cư dân thành công",
                        residentService.getCurrentResident()
                )
        );
    }
}
