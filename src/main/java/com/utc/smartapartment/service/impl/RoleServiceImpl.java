package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.RolesDTO;
import com.utc.smartapartment.entity.Roles;
import com.utc.smartapartment.repository.RoleRepository;
import com.utc.smartapartment.service.iRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements iRoleService {
    private final RoleRepository roleRepository;

    @Override
    public List<Roles> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Optional<Roles> findById(Long id) {
        return roleRepository.findById(id);
    }

    @Override
    public Roles save(Roles role) {
        return roleRepository.save(role);
    }

    @Override
    public void deleteById(Long id) {
        roleRepository.deleteById(id);
    }
}
