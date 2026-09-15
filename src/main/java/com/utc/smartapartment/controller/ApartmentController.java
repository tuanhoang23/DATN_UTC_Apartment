package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.dto.request.AddOwnerDTO;
import com.utc.smartapartment.dto.request.ChangeOwnerDTO;
import com.utc.smartapartment.service.iApartmentOwnerService;
import com.utc.smartapartment.service.iApartmentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/v1/apartment")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class ApartmentController {

    iApartmentService apartmentService;
    iApartmentOwnerService apartmentOwnerService;

    @PostMapping("/add")
    public ResponseEntity<ApartmentDTO> add(@RequestBody ApartmentDTO dto) throws BadRequestException {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apartmentService.save(dto));
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<ApartmentDTO>> getAllBuilding() {
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(apartmentService.findAll());
    }

    @GetMapping("/getOne/{id}")
    public ResponseEntity<Optional<ApartmentDTO>> getOneBuilding(@PathVariable("id") long id) {
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(apartmentService.findById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ApartmentDTO> updateUser(@PathVariable("id") Long id , @RequestBody ApartmentDTO apartmentDTO){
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




}
