package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.FloorRequestDTO;
import com.utc.smartapartment.entity.Building;
import com.utc.smartapartment.entity.Floor;
import com.utc.smartapartment.mapper.FloorMapper;
import com.utc.smartapartment.repository.BuildingRepository;
import com.utc.smartapartment.repository.FloorRepository;
import com.utc.smartapartment.service.iFloorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class FloorServiceImpl implements iFloorService {
    FloorRepository floorRepository;
    FloorMapper floorMapper;
    BuildingRepository buildingRepository;


    @Override
    public List<FloorDTO> findAll() {
        List<Floor> floors = floorRepository.findAll();
        return floors.stream().map(floorMapper::toDto).toList();
    }

    @Override
    public Optional<FloorDTO> findById(Long id) {
        return floorRepository.findById(id).map(floorMapper::toDto);
    }

    @Override
    public List<FloorDTO> findByBuildingId(Long buildingId) {
        return floorRepository.findByBuildingId(buildingId)
                .stream()
                .map(floorMapper::toDto)
                .toList();
    }

    @Override
    public Optional<Floor> findByBuildingIdAndFloorNumber(Long buildingId, Integer floorNumber) {
        return floorRepository.findByBuildingIdAndFloorNumber(buildingId, floorNumber);
    }

    @Override
    public FloorDTO save(FloorDTO floorDto) {
        Building building = buildingRepository.findById(floorDto.getBuildingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy tòa nhà: " + floorDto.getBuildingId()
                        ));

        Floor floor = floorMapper.toEntity(floorDto);

        floor.setBuilding(building);

        Floor savedFloor = floorRepository.save(floor);

        return floorMapper.toDto(savedFloor);

    }

    @Override
    public List<FloorDTO> saveMany(FloorRequestDTO request) {
        Building building = buildingRepository.findById(request.getBuildingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy tòa nhà: " + request.getBuildingId()
                        ));

        List<Floor> floors = request.getFloors()
                .stream()
                .map(dto -> {
                    Floor floor = floorMapper.toEntity(dto);

                    // Quan trọng
                    floor.setBuilding(building);

                    return floor;
                })
                .toList();

        return floorRepository.saveAll(floors)
                .stream()
                .map(floorMapper::toDto)
                .toList();
    }


    @Override
    public void deleteById(Long id) {
        floorRepository.deleteById(id);
    }
}
