package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.ElectricityRecordDTO;
import com.utc.smartapartment.entity.ElectricityRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface iElectricityRecordService {
    List<ElectricityRecordDTO> findAll();
    ElectricityRecordDTO findById(Long id);
    ElectricityRecordDTO findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);
    List<ElectricityRecordDTO> findByApartmentId(Long apartmentId);
    ElectricityRecordDTO save(ElectricityRecordDTO record);
    void deleteById(Long id);
    List<ElectricityRecordDTO> findByReadingMonth(LocalDate readingMonth);

}