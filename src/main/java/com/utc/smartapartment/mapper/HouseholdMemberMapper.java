package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.HouseholdDTO;
import com.utc.smartapartment.dto.HouseholdMemberDTO;
import com.utc.smartapartment.entity.Household;
import com.utc.smartapartment.entity.HouseholdMember;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface HouseholdMemberMapper {

    public HouseholdMemberDTO toDto(HouseholdMember householdMemberEntity);

    public HouseholdMember toEntity(HouseholdMemberDTO householdMemberDTO);
}
