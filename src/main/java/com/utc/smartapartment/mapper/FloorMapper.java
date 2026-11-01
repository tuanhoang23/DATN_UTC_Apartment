package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.Projection.FloorProjection;
import com.utc.smartapartment.dto.request.FloorRequestDTO;
import com.utc.smartapartment.entity.Floor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FloorMapper {
    @Mapping(target = "buildingId", source = "building.id")
    public FloorDTO toDto(Floor floorEntity);


//    List<FloorRequestDTO> toDtoList(List<Floor> floors);

    @Mapping(target = "id", source = "floorId")
    public FloorDTO toDtoPr(FloorProjection projection);

    @Mapping(target = "building", ignore = true)
    public Floor toEntity(FloorDTO floorDTO);

    @Mapping(target = "id", ignore = true)
    void updateFloor(
            FloorDTO floorDTO,
            @MappingTarget Floor floor
    );

}
