package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.ElectricityRecord;
import com.utc.smartapartment.repository.ElectricityRecordRepository;
import com.utc.smartapartment.service.iElectricityRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ElectricityRecordServiceImpl implements iElectricityRecordService {
    private final ElectricityRecordRepository repository;

    @Override
    public List<ElectricityRecord> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<ElectricityRecord> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<ElectricityRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth) {
        return repository.findByApartmentIdAndReadingMonth(apartmentId, readingMonth);
    }

    @Override
    public List<ElectricityRecord> findByApartmentId(Long apartmentId) {
        return repository.findByApartmentId(apartmentId);
    }

    @Override
    public ElectricityRecord save(ElectricityRecord record) {
        return repository.save(record);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
