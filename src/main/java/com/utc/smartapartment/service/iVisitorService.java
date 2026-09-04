package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Visitor;
import java.util.List;
import java.util.Optional;

public interface iVisitorService {
    List<Visitor> findAll();
    Optional<Visitor> findById(Long id);
    Optional<Visitor> findByCitizenId(String citizenId);
    boolean existsByCitizenId(String citizenId);
    Visitor save(Visitor visitor);
    void deleteById(Long id);
}