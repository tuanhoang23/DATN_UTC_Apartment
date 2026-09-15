package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.HouseholdMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember, Long> {
    List<HouseholdMember> findByHouseholdId(Long householdId);
    HouseholdMember findByResidentId(Long residentId);
    Optional<HouseholdMember> findByHouseholdIdAndResidentId(Long householdId, Long residentId);
    boolean existsByHouseholdId(Long household_id);
    void deleteByHouseholdId(Long id);
}