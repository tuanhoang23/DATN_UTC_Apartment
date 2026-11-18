package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.entity.Resident;
import org.apache.coyote.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface iResidentService {
    List<ResidentDTO> findAll();
    Page<ResidentDTO> getAllResidents(
            String keyword,
            String status,
            String residenceType,
            Pageable pageable);
    Optional<ResidentDTO> findById(Long id);
    List<Resident> findByApartmentId(Long apartmentId);
    Optional<Resident> findByUserId(Long userId);
    Optional<Resident> findByCitizenId(String citizenId);
    boolean existsByCitizenId(String citizenId);
    List<Resident> findByStatus(String status);
    ResidentDTO save(ResidentDTO resident) throws BadRequestException;
    ResidentDTO deleteById(Long id);
    ResidentDTO updateResident(Long id , ResidentDTO residentDTO);
    ResidentDTO addToApartment(Long apartmentId , ResidentDTO residentDTO) throws BadRequestException;
    void changeStatus(Long residentId);
    List<ResidentDTO> getActiveMembersByApartmentId (Long apartmentId);
    ResidentDTO getCurrentResident();
    ResidentDTO removeResidentFromApartment(Long apartmentId, Long residentId);
}
