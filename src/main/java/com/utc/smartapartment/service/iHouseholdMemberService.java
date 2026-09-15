package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.dto.HouseholdMemberDTO;
import com.utc.smartapartment.entity.Household;
import com.utc.smartapartment.entity.HouseholdMember;
import com.utc.smartapartment.entity.Resident;

import java.util.List;
import java.util.Optional;

public interface iHouseholdMemberService {
    List<HouseholdMember> findAll();
    Optional<HouseholdMember> findById(Long id);
    List<HouseholdMember> findByHouseholdId(Long householdId);
    HouseholdMember findByResidentId(Long residentId);
    Optional<HouseholdMember> findByHouseholdIdAndResidentId(Long householdId, Long residentId);
    HouseholdMemberDTO createHouseHoldMember(Long houseHoldId, Resident residentId, String relationship , boolean isHead);
    void deleteById(Long id);
    void changeHeadResident(Household household);
    void deleteByHouseholdId(Long id);
}