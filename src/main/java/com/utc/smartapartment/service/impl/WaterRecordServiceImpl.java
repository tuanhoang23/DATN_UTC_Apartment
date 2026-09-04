package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.WaterRecord;
import com.utc.smartapartment.repository.WaterRecordRepository;
import com.utc.smartapartment.service.iWaterRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WaterRecordServiceImpl implements iWaterRecordService {
    private final WaterRecordRepository repository;

    @Override
    public List<WaterRecord> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<WaterRecord> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<WaterRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth) {
        return repository.findByApartmentIdAndReadingMonth(apartmentId, readingMonth);
    }

    @Override
    public List<WaterRecord> findByApartmentId(Long apartmentId) {
        return repository.findByApartmentId(apartmentId);
    }

    @Override
    public WaterRecord save(WaterRecord record) {
        return repository.save(record);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
