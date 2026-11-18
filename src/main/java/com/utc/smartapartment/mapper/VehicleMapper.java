package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.VehicleDTO;
import com.utc.smartapartment.entity.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface VehicleMapper {

    @Mapping(source = "resident.id", target = "residentId")
    @Mapping(source = "resident.fullName", target = "residentName")
    @Mapping(source = "resident.phone", target = "residentPhone")
    @Mapping(source = "resident.apartment.id", target = "apartmentId")
    @Mapping(source = "resident.apartment.apartmentCode", target = "apartmentCode")
    VehicleDTO toDto(Vehicle vehicle);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "resident", ignore = true)
    @Mapping(target = "registeredAt", ignore = true)
    Vehicle toEntity(VehicleDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "resident", ignore = true)
    @Mapping(target = "registeredAt", ignore = true)
    void updateEntity(@MappingTarget Vehicle vehicle, VehicleDTO dto);
}
