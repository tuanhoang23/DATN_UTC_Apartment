package com.utc.smartapartment.mapper;

import com.utc.smartapartment.dto.RolesDTO;
import com.utc.smartapartment.entity.Roles;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    public RolesDTO toDto(Roles roleEntity);
    public Roles toEntity(RolesDTO roleDto);
}
