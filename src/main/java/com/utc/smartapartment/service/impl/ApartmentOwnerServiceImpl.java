package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.service.iApartmentOwnerService;

import java.util.List;

public class ApartmentOwnerServiceImpl implements iApartmentOwnerService {
    @Override
    public List<ApartmentOwnerDTO> findAll() {
        return List.of();
    }

    @Override
    public ApartmentOwnerDTO findById(Long id) {
        return null;
    }

    @Override
    public List<ApartmentOwnerDTO> findByApartmentId(Long apartmentId) {
        return List.of();
    }

    @Override
    public List<ApartmentOwnerDTO> findByResidentId(Long residentId) {
        return List.of();
    }

    @Override
    public ApartmentOwnerDTO add(ApartmentOwnerDTO dto) {
        return null;
    }

    @Override
    public ApartmentOwnerDTO deleteById(Long id) {
        return null;
    }

    @Override
    public ApartmentOwnerDTO update(Long id, ApartmentOwnerDTO dto) {
        return null;
    }
}
