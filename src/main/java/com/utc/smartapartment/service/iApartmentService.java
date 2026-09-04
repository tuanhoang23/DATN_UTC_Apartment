package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.entity.Apartment;
import java.util.List;
import java.util.Optional;

public interface iApartmentService {
    List<ApartmentDTO> findAll();
    Optional<ApartmentDTO> findById(Long id);
    Optional<Apartment> findByApartmentCode(String code);
    List<Apartment> findByFloorId(Long floorId);
    List<Apartment> findByStatus(String status);
    ApartmentDTO save(ApartmentDTO apartment);
    void deleteById(Long id);
    ApartmentDTO update(Long id ,ApartmentDTO apartment);
    ApartmentDTO updateStatus(Long id , ApartmentStatus status);
}