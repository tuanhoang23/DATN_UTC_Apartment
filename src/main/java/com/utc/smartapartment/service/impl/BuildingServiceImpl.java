package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.entity.Building;
import com.utc.smartapartment.mapper.BuildingMapper;
import com.utc.smartapartment.repository.BuildingRepository;
import com.utc.smartapartment.service.iBuildingService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class BuildingServiceImpl implements iBuildingService {
    BuildingRepository buildingRepository;
    BuildingMapper buildingMapper;



    @Override
    public List<BuildingDTO> findAll() {
        List <Building> buildings = buildingRepository.findAll();

        return buildings.stream()
                .map(buildingMapper::toDto)
                .toList();
    }

    @Override
    public Optional<BuildingDTO> findById(Long id) {

        return buildingRepository.findById(id).map(buildingMapper::toDto);
    }

    @Override
    public Optional<Building> findByBuildingCode(String code) {
        return buildingRepository.findByBuildingCode(code);
    }

    @Override
    public Building save(Building building) {
        return buildingRepository.save(building);
    }

    @Override
    public Boolean deleteById(Long id) {
        if(buildingRepository.existsById(id)){
            buildingRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public BuildingDTO add(BuildingDTO buildingdto) throws BadRequestException {
        if (buildingRepository.existsByBuildingCode(buildingdto.getBuildingCode())) {
            throw new BadRequestException(
                    "Mã tòa nhà đã tồn tại: " + buildingdto.getBuildingCode()
            );
        }

        Building building = buildingMapper.toEntity(buildingdto);

        Building savedBuilding =
                buildingRepository.save(building);

        return buildingMapper.toDto(savedBuilding);
    }
}
