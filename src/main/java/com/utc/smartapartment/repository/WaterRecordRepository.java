package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.ElectricityRecord;
import com.utc.smartapartment.entity.WaterRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WaterRecordRepository extends JpaRepository<WaterRecord, Long> {
    Optional<WaterRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);
    Optional<WaterRecord> findByApartmentIdAndReadingMonthBetween(
            Long apartmentId,
            LocalDate startDate,
            LocalDate endDate
    );
    List<WaterRecord> findByApartmentId(Long apartmentId);
    Optional<WaterRecord> findTopByApartmentIdAndReadingMonthBeforeOrderByReadingMonthDesc(
            Long apartmentId,
            LocalDate readingMonth
    );

    List<WaterRecord> findByReadingMonth(LocalDate readingMonth);
}