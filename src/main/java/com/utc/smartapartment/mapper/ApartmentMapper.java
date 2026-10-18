package com.utc.smartapartment.mapper;

import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.Projection.ApartmentProjection;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.Users;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ApartmentMapper {
    @Mapping(target = "floorId", source = "floor.id")
    ApartmentDTO toDto(Apartment apartmentEntity);

    ApartmentDTO toDto(ApartmentProjection projection);

    @Mapping(target = "floor", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Apartment toEntity(ApartmentDTO apartmentDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "floor", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateToApartmentEntity(@MappingTarget Apartment apartmentEntity , ApartmentDTO apartmentDTO);

}
