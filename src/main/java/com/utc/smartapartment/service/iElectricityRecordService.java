package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.ElectricityRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iElectricityRecordService {
    List<ElectricityRecord> findAll();
    Optional<ElectricityRecord> findById(Long id);
    Optional<ElectricityRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);
    List<ElectricityRecord> findByApartmentId(Long apartmentId);
    ElectricityRecord save(ElectricityRecord record);
    void deleteById(Long id);
}