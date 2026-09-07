package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.FloorDTO;
import com.utc.smartapartment.dto.HouseholdDTO;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Floor;
import com.utc.smartapartment.entity.Household;
import com.utc.smartapartment.entity.Users;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface HouseholdMapper {


    public HouseholdDTO toDto(Household householdEntity);

    public Household toEntity(HouseholdDTO householdDTO);

    void updateToHouseHoldEntity(@MappingTarget Household userEnhouseholdEntitytity , HouseholdDTO householdDTO);
}
