package com.utc.smartapartment.controller;


import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.service.iBuildingService;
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
@RequestMapping("/v1/building")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class BuildingController {

    iBuildingService buildingService;

    @PostMapping("/add")
    public ResponseEntity<BuildingDTO> add(@RequestBody BuildingDTO dto) throws BadRequestException {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(buildingService.add(dto));
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<BuildingDTO>> getAllBuilding() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(buildingService.findAll());
    }

    @GetMapping("/getOne/{id}")
    public ResponseEntity<Optional<BuildingDTO>> getOneBuilding(@PathVariable("id") long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(buildingService.findById(id));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteBuilding(@PathVariable("id") Long id) {
        if(buildingService.deleteById(id)){
            return ResponseEntity.status(HttpStatus.OK)
                    .body("Xóa thành công");
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Xóa tòa nhà không thành công");

    }

    @PutMapping("/update/{id}")
    public ResponseEntity<BuildingDTO> updateBuilding(
            @PathVariable("id") Long id,
            @RequestBody BuildingDTO dto
    ) {
        return ResponseEntity.ok(buildingService.update(id, dto));
    }

}
