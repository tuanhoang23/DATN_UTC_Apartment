package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.FacilityBookingDTO;
import com.utc.smartapartment.entity.FacilityBooking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FacilityBookingMapper {
    @Mapping(target = "facilityId", source = "facility.id")
    @Mapping(target = "facilityName", source = "facility.name")
    @Mapping(target = "location", source = "facility.location")
    @Mapping(target = "fee", source = "facility.fee")
    @Mapping(target = "residentId", source = "resident.id")
    @Mapping(target = "residentName", source = "resident.fullName")
    @Mapping(target = "apartmentCode", source = "resident.apartment.apartmentCode")
    @Mapping(target = "phone", source = "resident.phone")
    FacilityBookingDTO toDTO(FacilityBooking booking);
}
