package com.utc.smartapartment.mapper;


import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.entity.Visitor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface VisitorMapper {


    public Visitor toEntity(VisitorDTO visitorDTO);

    public VisitorDTO toDto(Visitor visitor);

}
