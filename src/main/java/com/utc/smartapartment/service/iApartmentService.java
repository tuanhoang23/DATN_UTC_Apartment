package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.ResidentDTO;
import com.utc.smartapartment.entity.Apartment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface iApartmentService {
    Page<ApartmentDTO> findAll(
            String keyword,
            Long buildingId,
            String status,
            Pageable pageable
    );

//    List<ApartmentDTO> findAll();

    List<ApartmentDTO> findByBuildingId(Long buildingId);

    Optional<ApartmentDTO> findById(Long id);
    Optional<Apartment> findByApartmentCode(String code);
    List<Apartment> findByFloorId(Long floorId);
    List<Apartment> findByStatus(String status);
    ApartmentDTO save(ApartmentDTO apartment);
    void deleteById(Long id);
    ApartmentDTO update(Long id ,ApartmentDTO apartment);
    ApartmentDTO updateStatus(Long id , ApartmentStatus status);
    List<com.utc.smartapartment.dto.MyApartmentDTO> getMyApartments();
}