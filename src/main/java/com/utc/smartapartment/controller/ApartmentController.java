package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.MyApartmentDTO;
import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.dto.request.AddOwnerDTO;
import com.utc.smartapartment.dto.request.ChangeOwnerDTO;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.service.iApartmentOwnerService;
import com.utc.smartapartment.service.iApartmentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/v1/apartment")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ApartmentController {

    iApartmentService apartmentService;
    ApartmentRepository apartmentRepository;
    iApartmentOwnerService apartmentOwnerService;

    @PostMapping("/add")
    public ResponseEntity<ApartmentDTO> add(@RequestBody ApartmentDTO dto) throws BadRequestException {
        if (apartmentRepository.existsByApartmentCode(dto.getApartmentCode())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mã căn hộ đã tồn tại"
            );
        }
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apartmentService.save(dto));
    }

//    @GetMapping("/getAll")
//    public ResponseEntity<List<ApartmentDTO>> getAllApartment() {
//        return ResponseEntity
//                .status(HttpStatus.OK)
//                .body(apartmentService.findAll());
//    }
    @GetMapping("/getAll")
    public ResponseEntity<Page<ApartmentDTO>> getAllApartment(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(1, Math.min(size, 500));

        Pageable pageable = PageRequest.of(safePage, safeSize);

        return ResponseEntity.ok(
                apartmentService.findAll(
                        keyword,
                        buildingId,
                        status,
                        pageable
                )
        );
    }

    @GetMapping("/getOne/{id}")
    public ResponseEntity<Optional<ApartmentDTO>> getOneApartment(@PathVariable("id") long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apartmentService.findById(id));
    }

    @GetMapping("/by-building/{buildingId}")
    public ResponseEntity<List<ApartmentDTO>> getByBuildingId(@PathVariable("buildingId") Long buildingId) {
        return ResponseEntity.ok(apartmentService.findByBuildingId(buildingId));
    }

    @GetMapping("/my-apartments")
    public ResponseEntity<ApiResponse<List<MyApartmentDTO>>> getMyApartments() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy danh sách căn hộ của cư dân thành công",
                        apartmentService.getMyApartments()
                )
        );
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApartmentDTO> update(@PathVariable("id") Long id , @RequestBody ApartmentDTO apartmentDTO){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apartmentService.update(id,apartmentDTO));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApartmentDTO> status(@PathVariable("id") Long id , @RequestBody ApartmentStatus status){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apartmentService.updateStatus(id,status));
    }

    @PostMapping("/addowner/{id}")
    public ResponseEntity<ApiResponse<ApartmentOwnerDTO>> addowner(@RequestBody AddOwnerDTO resident, @PathVariable("id") Long apartnemtId ) throws BadRequestException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        "thêm chủ sở hữu căn hộ thành công",
                        apartmentOwnerService.addOwnerToApartment(resident,apartnemtId)
                ));
    }

    @PutMapping("/change-owner")
    public ResponseEntity<ApiResponse<ApartmentOwnerDTO>> changeOwner(@RequestBody ChangeOwnerDTO dto) throws BadRequestException {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Đổi chủ sở hữu căn hộ thành công",
                        apartmentOwnerService.changeOwner(dto)
                )
        );
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<String>> delete(@PathVariable("id") Long id) throws BadRequestException {
        apartmentService.deleteById(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Xóa thành công",
                        null
                )
        );
    }
}
