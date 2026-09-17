package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.ElectricityRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ElectricityRecordRepository extends JpaRepository<ElectricityRecord, Long> {
    Optional<ElectricityRecord> findByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);

    // Find all electricity records for an apartment
    java.util.List<ElectricityRecord> findByApartmentId(Long apartmentId);

    Optional<ElectricityRecord> findTopByApartmentIdAndReadingMonthBeforeOrderByReadingMonthDesc(Long apartmentId, LocalDate readingMonth);
    boolean existsByApartmentIdAndReadingMonth(Long apartmentId, LocalDate readingMonth);

    List<ElectricityRecord> findByReadingMonth(LocalDate readingMonth);


    ElectricityRecord findOneByReadingMonth(LocalDate readingMonth);
}