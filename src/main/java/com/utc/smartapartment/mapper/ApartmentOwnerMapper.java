package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.ApartmentOwner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ApartmentOwnerMapper {

    @Mapping(source = "apartment.id", target = "apartmentId")
    @Mapping(source = "resident.id", target = "residentId")
    ApartmentOwnerDTO toDto(ApartmentOwner ApartmentOwnerEntity);

    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "resident", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ApartmentOwner toEntity(ApartmentOwnerDTO ApartmentOwnerDTO);

    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "resident", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateToApartmentOwnerEntity(@MappingTarget ApartmentOwner ApartmentOwnerEntity , ApartmentOwnerDTO apartmentDTO);
}
