package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.entity.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResidentRepository extends JpaRepository<Resident, Long> {
    List<Resident> findByApartmentId(Long apartmentId);

    Optional<Resident> findByUserId(Long userId);

    Optional<Resident> findByCitizenId(String citizenId);

    boolean existsByCitizenId(String citizenId);

    List<Resident> findByStatus(String status);

    List<Resident> findByApartmentIdAndStatus(Long apartmentId, ResidentStatus residentStatus);
}