package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.ChangePasswordRequest;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Users;
import org.apache.coyote.BadRequestException;

import java.util.List;
import java.util.Optional;

public interface iUserService {
    List<UserDTO> findAll();
    public UserDTO add(UserDTO dto) throws BadRequestException;
    UserDTO findById(Long id);
    Optional<Users> findByUsername(String username);
    Users save(Users user);
    Boolean deleteById(Long id);
    UserDTO update(Long id , UserDTO user);
    void updatePwd(String username, ChangePasswordRequest pwd);
    String findRole(UserDTO username);
    Users getCurrentUser();
    UserDTO getMyProfile();

}