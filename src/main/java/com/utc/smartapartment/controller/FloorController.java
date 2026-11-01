package com.utc.smartapartment.controller;


import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.request.FloorRequestDTO;
import com.utc.smartapartment.service.iFloorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/v1/floor")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class FloorController {

    iFloorService floorService;

    @PostMapping("/addone")
    public ResponseEntity<FloorDTO> addOne(@RequestBody FloorDTO dto){

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(floorService.save(dto));
    }
//    @PostMapping("/addmany")
//    public ResponseEntity<List<FloorDTO>> addMany(@RequestBody FloorDTO dto){
//
//        return ResponseEntity
//                .status(HttpStatus.CREATED)
//                .body(floorService.saveMany(dto));
//    }

    @GetMapping("/getAll")
    public ResponseEntity<List<FloorDTO>> getAllBuilding() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(floorService.findAll());
    }

    @GetMapping("/getOne/{id}")
    public ResponseEntity<Optional<FloorDTO>> getOneBuilding(@PathVariable("id") long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(floorService.findById(id));
    }

    @GetMapping("/floor/by-building/{id}")
    public ResponseEntity<List<FloorDTO>> getFloorByBuildingId(@PathVariable("id") long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(floorService.findByBuildingId(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<FloorDTO> updateFloor(
            @PathVariable("id") Long id,
            @RequestBody FloorDTO dto
    ) {
        return ResponseEntity.ok(floorService.update(id, dto));
    }
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteFloor(@PathVariable("id") Long id) {
        floorService.deleteById(id);
        return ResponseEntity.ok("Xóa tầng thành công");
    }
}
