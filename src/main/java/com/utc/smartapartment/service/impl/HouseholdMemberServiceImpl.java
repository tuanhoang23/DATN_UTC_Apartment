package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.HouseholdMemberDTO;
import com.utc.smartapartment.entity.Household;
import com.utc.smartapartment.entity.HouseholdMember;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.HouseholdMemberMapper;
import com.utc.smartapartment.repository.HouseholdMemberRepository;
import com.utc.smartapartment.repository.HouseholdRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.service.iHouseholdMemberService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class HouseholdMemberServiceImpl implements iHouseholdMemberService {
    HouseholdMemberRepository repository;
    HouseholdMemberMapper householdMemberMapper;
    HouseholdRepository householdRepository;
    ResidentRepository residentRepository;

    @Override
    public List<HouseholdMember> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<HouseholdMember> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<HouseholdMember> findByHouseholdId(Long householdId) {
        return repository.findByHouseholdId(householdId);
    }

    @Override
    public HouseholdMember findByResidentId(Long residentId) {
        return repository.findByResidentId(residentId);
    }

    @Override
    public Optional<HouseholdMember> findByHouseholdIdAndResidentId(Long householdId, Long residentId) {
        return repository.findByHouseholdIdAndResidentId(householdId, residentId);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @Transactional
    public HouseholdMemberDTO createHouseHoldMember(Long houseHoldId, Resident resident, String relationship , boolean isHead) {

        Household household  = householdRepository.findById(houseHoldId).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Không tìm thấy household : " + houseHoldId
                )
        );

        HouseholdMember member = new HouseholdMember();

        member.setHousehold(household);
        member.setResident(resident);
        member.setIsHead(isHead);
        member.setRelationship(relationship);
        member.setCreatedAt(LocalDateTime.now());

        return householdMemberMapper.toDto(repository.save(member));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void changeHeadResident(Household household) {
        List<HouseholdMember> members =
                repository
                        .findByHouseholdId(household.getId());

        HouseholdMember newHeadMember = members.stream()
                .filter(member ->
                        member.getResident().getId()
                                .equals(household.getHeadResident().getId())
                )
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Resident không tồn tại trong hộ gia đình"
                        )
                );

        HouseholdMember currentHeadMember = members.stream()
                .filter(member -> Boolean.TRUE.equals(member.getIsHead()))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Hộ gia đình chưa có chủ hộ"
                        )
                );

        if (currentHeadMember.getId()
                .equals(newHeadMember.getId())) {
            return;
        }


        currentHeadMember.setIsHead(false);
        currentHeadMember.setRelationship("MEMBER");
        newHeadMember.setIsHead(true);
        newHeadMember.setRelationship("OWNER");

    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void deleteByHouseholdId(Long id) {
        HouseholdMember householdMember = repository.findById(id)
                .orElseThrow(() ->
                new ResourceNotFoundException(
                        "không tìm thấy household member : " + id
                )
        );

        repository
                .deleteByHouseholdId(householdMember.getId());
    }
}
