package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.dto.Projection.BuildingProjection;
import com.utc.smartapartment.entity.Building;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface BuildingMapper {

    public BuildingDTO toDto(Building buildingEntity);

    @Mapping(source = "totalApartments", target = "totalApartments")
    public BuildingDTO toDtoPr(BuildingProjection projection);

    public Building toEntity(BuildingDTO buildingDto);

    @Mapping(target = "id", ignore = true)
    void updateEntity(
            BuildingDTO dto,
            @MappingTarget Building building
    );
}
