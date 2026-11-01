package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.request.FloorRequestDTO;
import com.utc.smartapartment.entity.Floor;
import java.util.List;
import java.util.Optional;

public interface iFloorService {
    List<FloorDTO> findAll();
    Optional<FloorDTO> findById(Long id);
    List<FloorDTO> findByBuildingId(Long buildingId);
    Optional<Floor> findByBuildingIdAndFloorNumber(Long buildingId, Integer floorNumber);
    FloorDTO save(FloorDTO floor);
    public List<FloorDTO> saveMany(List<Floor> request);
    void deleteById(Long id);
    FloorDTO update(Long id, FloorDTO dto);
}