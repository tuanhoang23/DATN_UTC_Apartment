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
    @Mapping(source = "apartment.id", target = "apartmentId")
    @Mapping(source = "registeredBy.id", target = "registeredBy")
    VisitorRegistrationDTO toDto(VisitorRegistration visitorRegistration);

    @Mapping(target = "visitor", ignore = true)
    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "registeredBy", ignore = true)
    VisitorRegistration toEntity(VisitorRegistrationDTO dto);
}
