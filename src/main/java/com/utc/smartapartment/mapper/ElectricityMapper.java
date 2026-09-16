package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.BuildingDTO;
import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.entity.Building;
import com.utc.smartapartment.entity.ElectricityRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ElectricityMapper {

    @Mapping(source = "apartment.id", target = "apartmentId")
    public ElectricityRecordDTO toDto(ElectricityRecord electricityRecordEntity);

    @Mapping(target = "apartment", ignore = true)
    public ElectricityRecord toEntity(ElectricityRecordDTO electricityRecordDTO);
}
