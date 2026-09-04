package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.WaterRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface WaterRecordRepository extends JpaRepository<WaterRecord, Long> {
    Optional<WaterRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);

    java.util.List<WaterRecord> findByApartmentId(Long apartmentId);
}