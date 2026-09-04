package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.WaterRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iWaterRecordService {
    List<WaterRecord> findAll();
    Optional<WaterRecord> findById(Long id);
    Optional<WaterRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);
    List<WaterRecord> findByApartmentId(Long apartmentId);
    WaterRecord save(WaterRecord record);
    void deleteById(Long id);
}