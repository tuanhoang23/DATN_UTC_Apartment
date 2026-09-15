package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.dto.request.AddOwnerDTO;
import com.utc.smartapartment.dto.request.ChangeOwnerDTO;
import com.utc.smartapartment.entity.ApartmentOwner;
import org.apache.coyote.BadRequestException;

import java.util.List;

public interface iApartmentOwnerService {
    List<ApartmentOwnerDTO> findAll();
    ApartmentOwnerDTO findById(Long id);
    List<ApartmentOwnerDTO> findByApartmentId(Long apartmentId);
    List<ApartmentOwnerDTO> findByResidentId(Long residentId);
    ApartmentOwnerDTO addOwnerToApartment(AddOwnerDTO residentId, Long apartmentId);
    ApartmentOwnerDTO changeOwner(ChangeOwnerDTO dto ) throws BadRequestException;
    ApartmentOwnerDTO deleteById(Long id);
    ApartmentOwnerDTO update(Long id, ApartmentOwnerDTO dto);
}
