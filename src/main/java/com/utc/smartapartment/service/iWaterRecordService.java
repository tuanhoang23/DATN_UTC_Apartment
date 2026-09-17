package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.dto.WaterRecordDTO;
import com.utc.smartapartment.entity.WaterRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iWaterRecordService {
    List<WaterRecordDTO> findAll();
    Optional<WaterRecord> findById(Long id);
    WaterRecordDTO findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);
    List<WaterRecordDTO> findByApartmentId(Long apartmentId);
    WaterRecordDTO save(WaterRecordDTO record);
    void deleteById(Long id);
    List<WaterRecordDTO> findByReadingMonth(LocalDate readingMonth);
}