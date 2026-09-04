package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Complaint;
import com.utc.smartapartment.repository.ComplaintRepository;
import com.utc.smartapartment.service.iComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements iComplaintService {
    private final ComplaintRepository repository;

    @Override
    public List<Complaint> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Complaint> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Complaint> findByResidentId(Long residentId) {
        return repository.findAll().stream()
                .filter(c -> c.getResident() != null && c.getResident().getId().equals(residentId))
                .toList();
    }

    @Override
    public List<Complaint> findByApartmentId(Long apartmentId) {
        return repository.findAll().stream()
                .filter(c -> c.getApartment() != null && c.getApartment().getId().equals(apartmentId))
                .toList();
    }

    @Override
    public Complaint save(Complaint complaint) {
        return repository.save(complaint);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
