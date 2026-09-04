package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.entity.Floor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FloorMapper {
    @Mapping(target = "buildingId", source = "building.id")
    public FloorDTO toDto(Floor floorEntity);
    @Mapping(target = "building", ignore = true)
    public Floor toEntity(FloorDTO floorDTO);

}
