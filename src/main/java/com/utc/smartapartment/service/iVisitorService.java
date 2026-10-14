package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.entity.Visitor;
import java.util.List;
import java.util.Optional;

public interface iVisitorService {
    List<Visitor> findAll();
    Optional<Visitor> findById(Long id);
    Optional<Visitor> findByCitizenId(String citizenId);
    boolean existsByCitizenId(String citizenId);
    void deleteById(Long id);



    VisitorDTO create(VisitorDTO dto);

    VisitorDTO getDetail(Long id);

    List<VisitorDTO> getAll();

    VisitorDTO update(Long id, VisitorDTO dto);

    void delete(Long id);
}