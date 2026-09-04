package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.entity.Building;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BuildingMapper {

    public BuildingDTO toDto(Building buildingEntity);

    public Building toEntity(BuildingDTO buildingDto);

}
