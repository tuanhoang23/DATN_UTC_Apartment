package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.entity.Building;
import org.apache.coyote.BadRequestException;

import java.util.List;
import java.util.Optional;

public interface iBuildingService {
    List<BuildingDTO> findAll();
    Optional<BuildingDTO> findById(Long id);
    Optional<Building> findByBuildingCode(String code);
    Building save(Building building);
    Boolean deleteById(Long id);
    public BuildingDTO add(BuildingDTO building) throws BadRequestException;
    public BuildingDTO update(Long id, BuildingDTO dto);
}