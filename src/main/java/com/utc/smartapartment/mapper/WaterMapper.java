package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.entity.ElectricityRecord;
import com.utc.smartapartment.entity.WaterRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface WaterMapper {

    @Mapping(source = "apartment.id", target = "apartmentId")
    public WaterRecordDTO toDto(WaterRecord waterRecord);

    @Mapping(target = "apartment", ignore = true)
    public WaterRecord toEntity(WaterRecordDTO waterRecordDTO);
}
