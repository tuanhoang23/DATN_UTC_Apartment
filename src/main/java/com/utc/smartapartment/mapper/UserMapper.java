package com.utc.smartapartment.mapper;

import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Users;
import org.mapstruct.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    @Mapping(source = "roleId", target = "role.id")
    public Users toEntity(UserDTO dto);
    @Mapping(source = "role.id", target = "roleId")
    @Mapping(source = "role.name", target = "roleName")
    public UserDTO toDto(Users entity);
    @Mapping(target = "password", ignore = true)
    void updateToUserEntity(@MappingTarget Users userEntity , UserDTO userDto);
}
