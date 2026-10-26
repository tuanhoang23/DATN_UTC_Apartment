package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.Projection.ResidentProjection;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.Resident;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ResidentMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "apartment.id", target = "apartmentId")
    @Mapping(source = "apartment.apartmentCode", target = "apartmentCode")
    ResidentDTO toDto(Resident residentEntity);

    ResidentDTO toDtoPr(ResidentProjection residentProjection);


    @Mapping(target = "user", ignore = true)
    @Mapping(target = "apartment", ignore = true)
        @Mapping(target = "id", ignore = true)
    Resident toEntity(ResidentDTO residentDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "apartment", ignore = true)
        @Mapping(target = "createdAt", ignore = true)
    void updateToResidentEntity(@MappingTarget Resident residentEntity , ResidentDTO residentDTO);
}
