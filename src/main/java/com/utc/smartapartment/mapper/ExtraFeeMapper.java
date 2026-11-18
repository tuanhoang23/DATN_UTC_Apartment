package com.utc.smartapartment.mapper;

import com.utc.smartapartment.dto.ExtraFeeDTO;
import com.utc.smartapartment.entity.ExtraFee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)

public interface ExtraFeeMapper {

    @Mapping(target = "apartmentId", source = "apartment.id")
    @Mapping(target = "apartmentCode", source = "apartment.apartmentCode")
    @Mapping(target = "residentId", source = "resident.id")
    @Mapping(target = "residentName", source = "resident.fullName")
    @Mapping(target = "invoiceId", source = "invoice.id")
    ExtraFeeDTO toDto(ExtraFee extraFee);

    @Mapping(target = "apartment", ignore = true)
    @Mapping(target = "resident", ignore = true)
    @Mapping(target = "invoice", ignore = true)
    ExtraFee toEntity(ExtraFeeDTO extraFeeDTO);
}
