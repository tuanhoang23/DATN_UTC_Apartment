package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.entity.Building;
import com.utc.smartapartment.entity.Floor;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.BuildingMapper;
import com.utc.smartapartment.mapper.FloorMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.BuildingRepository;
import com.utc.smartapartment.repository.FloorRepository;
import com.utc.smartapartment.service.iBuildingService;
import com.utc.smartapartment.service.iFloorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class BuildingServiceImpl implements iBuildingService {
    BuildingRepository buildingRepository;
    BuildingMapper buildingMapper;
    iFloorService floorService;
    FloorRepository floorRepository;
    ApartmentRepository apartmentRepository;



    @Override
    public List<BuildingDTO> findAll() {
        try {
            return buildingRepository.findAllWithApartmentCount()
                    .stream()
                    .map(buildingMapper::toDtoPr)
                    .toList();
        } catch (Exception e) {
            return buildingRepository.findAll()
                    .stream()
                    .map(buildingMapper::toDto)
                    .toList();
        }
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

        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tòa nhà với ID: " + id));

        List<Floor> floors = floorRepository.findByBuildingId(id);
        for (Floor floor : floors) {
            if (apartmentRepository.existsByFloorId(floor.getId())) {
                throw new BusinessException(
                        "Không thể xóa tòa nhà \"" + building.getName() +
                                "\" vì vẫn còn căn hộ đang hoạt động tại Tầng " + floor.getFloorNumber() + "!"
                );
            }
        }
        if (!floors.isEmpty()) {
            floorRepository.deleteAll(floors);
        }
        buildingRepository.delete(building);
        return true;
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

        List<Floor> floors = IntStream
                .rangeClosed(1,savedBuilding.getNumberOfFloors())
                .mapToObj(i -> {
                    Floor floor = new Floor();
                    floor.setBuilding(savedBuilding);
                    floor.setFloorNumber(i);
                    floor.setDescription(
                            i == 1 ? "Tầng 1 (Sảnh & Shophouse)" : "Tầng căn hộ"
                    );
                    return floor;
                }).toList();


        floorService.saveMany(floors);

        return buildingMapper.toDto(savedBuilding);
    }

    public BuildingDTO update(Long id, BuildingDTO dto) {
        Building building = buildingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tòa nhà: " + id));


        buildingMapper.updateEntity(dto, building);

        Building updatedBuilding = buildingRepository.save(building);

        return buildingMapper.toDto(updatedBuilding);
    }
}
