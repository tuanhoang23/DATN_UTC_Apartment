package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Visitor;
import com.utc.smartapartment.repository.VisitorRepository;
import com.utc.smartapartment.service.iVisitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VisitorServiceImpl implements iVisitorService {
    private final VisitorRepository visitorRepository;

    @Override
    public List<Visitor> findAll() {
        return visitorRepository.findAll();
    }

    @Override
    public Optional<Visitor> findById(Long id) {
        return visitorRepository.findById(id);
    }

    @Override
    public Optional<Visitor> findByCitizenId(String citizenId) {
        return visitorRepository.findByCitizenId(citizenId);
    }

    @Override
    public boolean existsByCitizenId(String citizenId) {
        return visitorRepository.existsByCitizenId(citizenId);
    }

    @Override
    public Visitor save(Visitor visitor) {
        return visitorRepository.save(visitor);
    }

    @Override
    public void deleteById(Long id) {
        visitorRepository.deleteById(id);
    }
}
