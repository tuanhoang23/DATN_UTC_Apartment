package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Roles;
import java.util.List;
import java.util.Optional;


public interface iRoleService {
    List<Roles> findAll();
    Optional<Roles> findById(Long id);
    Roles save(Roles role);
    void deleteById(Long id);
}
