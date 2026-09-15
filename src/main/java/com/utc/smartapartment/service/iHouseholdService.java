package com.utc.smartapartment.service;

import com.utc.smartapartment.dto.HouseholdDTO;
import com.utc.smartapartment.entity.*;

import java.util.List;
import java.util.Optional;

public interface iHouseholdService {
    List<Household> findAll();
    Optional<Household> findById(Long id);
    Optional<Household> findByApartmentId(Long apartmentId);
    HouseholdDTO addResidentToHousehold(Long apartmentId , Resident resident);
    void deleteById(Long id);
    Integer checkNumberOfMembers (Long householdId);
    Household findByHeadResidenId(Long residentId);
    void reduceMember (Long id);
    void changeHeadApartment(ApartmentOwner owner);
    void changeHouseholdWhenNewOwnerOutside(Apartment apartment, Resident newResident);
}