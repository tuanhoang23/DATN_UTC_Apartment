package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.entity.ApartmentOwner;

import java.util.List;

public interface iApartmentOwnerService {
    List<ApartmentOwnerDTO> findAll();
    ApartmentOwnerDTO findById(Long id);
    List<ApartmentOwnerDTO> findByApartmentId(Long apartmentId);
    List<ApartmentOwnerDTO> findByResidentId(Long residentId);
    ApartmentOwnerDTO add(ApartmentOwnerDTO dto);
    ApartmentOwnerDTO deleteById(Long id);
    ApartmentOwnerDTO update(Long id, ApartmentOwnerDTO dto);
}
