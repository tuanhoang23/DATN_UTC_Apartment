package com.utc.smartapartment.mapper;

import com.utc.smartapartment.dto.MaintenanceRequestDTO;
import com.utc.smartapartment.entity.MaintenanceRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy =
                NullValuePropertyMappingStrategy.IGNORE
)
public interface MaintenanceRequestMapper {

    @Mapping(source = "apartment.id", target = "apartmentId")
    @Mapping(source = "apartment.apartmentCode", target = "apartmentCode")
    @Mapping(source = "apartment.floor.building.name", target = "buildingName")
    @Mapping(source = "createdBy.id", target = "createdBy")
    @Mapping(source = "createdBy.fullName", target = "residentName")
    @Mapping(source = "createdBy.phone", target = "phone")
    MaintenanceRequestDTO toDto(MaintenanceRequest entity);

    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    MaintenanceRequest toEntity(MaintenanceRequestDTO dto);
}