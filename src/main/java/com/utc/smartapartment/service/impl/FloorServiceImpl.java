package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.request.FloorRequestDTO;
import com.utc.smartapartment.entity.Building;
import com.utc.smartapartment.entity.Floor;
import com.utc.smartapartment.mapper.FloorMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.BuildingRepository;
import com.utc.smartapartment.repository.FloorRepository;
import com.utc.smartapartment.service.iFloorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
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
    ApartmentRepository apartmentRepository;


    @Override
    public List<FloorDTO> findAll() {
       return floorRepository.findFloorsWithApartmentCount()
               .stream()
               .map(floorMapper::toDtoPr)
               .toList();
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

    @PreAuthorize("hasRole('ADMIN')")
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

        building.incrementNumberOfFloors();
        buildingRepository.save(building);

        return floorMapper.toDto(savedFloor);

    }


    @Override
    public List<FloorDTO> saveMany(List<Floor> request) {

        return floorRepository.saveAll(request)
                .stream()
                .map(floorMapper::toDto)
                .toList();
    }


    @Override
    public void deleteById(Long id) {
        Floor floor = floorRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy tầng với ID: " + id
                        ));

        if (apartmentRepository.existsByFloorId(id)) {
            throw new BusinessException(
                    "Không thể xóa tầng vì vẫn còn căn hộ thuộc tầng này"
            );
        }

        floorRepository.delete(floor);

        Building building = floor.getBuilding();
        if (building != null) {
            building.reduceNumberOfFloors();
            buildingRepository.save(building);
        }
    }

    @Override
    public FloorDTO update(Long id, FloorDTO dto) {
        Floor floor = floorRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy tầng với ID: " + id
                        ));

        floorMapper.updateFloor(dto, floor);

        Floor updatedFloor = floorRepository.save(floor);

        return floorMapper.toDto(updatedFloor);
    }
}
