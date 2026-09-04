package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.HouseholdDTO;
import com.utc.smartapartment.entity.Floor;
import com.utc.smartapartment.entity.Household;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface HouseholdMapper {


    public HouseholdDTO toDto(Household householdEntity);

    public Household toEntity(HouseholdDTO householdDTO);
}
