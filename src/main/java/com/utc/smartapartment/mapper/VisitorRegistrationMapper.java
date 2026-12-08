package com.utc.smartapartment.mapper;

import com.utc.smartapartment.dto.VisitorRegistrationDTO;
import com.utc.smartapartment.entity.VisitorRegistration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy =
                NullValuePropertyMappingStrategy.IGNORE
)
public interface VisitorRegistrationMapper {
    @Mapping(source = "visitor.id", target = "visitorId")
    @Mapping(source = "visitor.fullName", target = "visitorName")
    @Mapping(source = "visitor.phone", target = "visitorPhone")
    @Mapping(source = "visitor.citizenId", target = "visitorCitizenId")
    @Mapping(source = "apartment.id", target = "apartmentId")
    @Mapping(source = "apartment.apartmentCode", target = "apartmentCode")
    @Mapping(source = "apartment.floor.building.name", target = "buildingName")
    @Mapping(source = "registeredBy.id", target = "registeredBy")
    @Mapping(source = "registeredBy.fullName", target = "registeredByName")
    @Mapping(target = "qrCodeBase64", ignore = true)
    VisitorRegistrationDTO toDto(VisitorRegistration visitorRegistration);

    @Mapping(target = "visitor", ignore = true)
    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "registeredBy", ignore = true)
    VisitorRegistration toEntity(VisitorRegistrationDTO dto);
}
