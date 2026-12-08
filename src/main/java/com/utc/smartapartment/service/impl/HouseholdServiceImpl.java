package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.UseStatus;
import com.utc.smartapartment.dto.HouseholdDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.HouseholdMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iApartmentService;
import com.utc.smartapartment.service.iHouseholdMemberService;
import com.utc.smartapartment.service.iHouseholdService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class HouseholdServiceImpl implements iHouseholdService {
    HouseholdRepository householdRepository;
    HouseholdMemberRepository householdMemberRepository;
    HouseholdMapper householdMapper;
    ApartmentRepository apartmentRepository;
    ResidentRepository residentRepository;
    iHouseholdMemberService householdMemberService;
    ApartmentOwnerRepository apartmentOwnerRepository;



    @Override
    public List<Household> findAll() {
        return householdRepository.findAll();
    }

    @Override
    public Optional<Household> findById(Long id) {
        return householdRepository.findById(id);
    }

    @Override
    public Optional<Household> findByApartmentId(Long apartmentId) {
        return householdRepository.findByApartmentId(apartmentId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public HouseholdDTO addResidentToHousehold(Long apartmentId ,Resident residentId) {

        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy căn hộ: " + apartmentId
                        )
                );


        Resident resident = residentRepository.findById(residentId.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy cư dân: " + residentId
                        )
                );
        Optional<Household> household =
                householdRepository.findByApartmentId(apartmentId);


        if (household.isEmpty()) {

            Household householdSave = new Household();

            householdSave.setApartment(apartment);
            householdSave.setHeadResident(resident);
            householdSave.setNumberOfMembers(1);
            householdSave.setStatus("ACTIVE");

            Household savedHousehold =
                    householdRepository.save(householdSave);

            Optional<ApartmentOwner> activeOwner = apartmentOwnerRepository.findByApartmentIdAndStatus(apartmentId, UseStatus.ACTIVE);
            boolean isOwner = activeOwner.isPresent()
                    && activeOwner.get().getResident() != null
                    && activeOwner.get().getResident().getId().equals(resident.getId());
            String initialRelationship = isOwner ? "OWNER" : "HEAD";

            householdMemberService.createHouseHoldMember(
                    savedHousehold.getId(),
                    resident,
                    initialRelationship,
                    true
            );

            return householdMapper.toDto(savedHousehold);
        }

        Household existingHousehold = household.get();

        householdMemberService.createHouseHoldMember(
                existingHousehold.getId(),
                resident,
                "MEMBER",
                false
        );
        existingHousehold.setNumberOfMembers(
                existingHousehold.getNumberOfMembers() + 1
        );

        householdRepository.save(existingHousehold);

        return householdMapper.toDto(existingHousehold);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void deleteById(Long id) {
        Household household = householdRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("khong tim thay ho : " + id)
                );

        householdRepository.deleteById(household.getId());
    }

    @Override
    public Integer checkNumberOfMembers(Long householdId) {
        Household household = householdRepository.findById(householdId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy hộ : " + householdId
                        )
                );
        return household.getNumberOfMembers();
    }

    @Override
    public Household findByHeadResidenId(Long residentId) {
        Household household = householdRepository
                .findByHeadResidentId(residentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy household của cư dân id : " + residentId
                        )
                );

        return household;
    }

    @Override
    public void reduceMember(Long id) {
        Household household = householdRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy hộ : " + id
                        )
                );
        household.setNumberOfMembers(
                household.getNumberOfMembers() - 1
        );
        householdRepository.save(household);
    }

    @Override
    public void changeHeadApartment(ApartmentOwner owner) {

        Resident newHeadResident = owner.getResident();
        Apartment apartment = owner.getApartment();

        Household household =
                householdRepository
                        .findByApartmentId(apartment.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy hộ gia đình"
                                )
                        );

        household.setHeadResident(newHeadResident);

        householdMemberService.changeHeadResident(household);

    }
    @Transactional
    @Override
    public void changeHouseholdWhenNewOwnerOutside(Apartment apartment, Resident newResident) {
        Household oldHousehold = householdRepository
                .findByApartmentId(apartment.getId())
                .orElse(null);

//        ApartmentOwner owner = apartmentOwnerRepository
//                .findByApartmentIdAndStatus(apartment.getId(),UseStatus.ACTIVE)
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy chủ sở hữu căn hộ"));


        if (oldHousehold != null) {

            List<HouseholdMember> householdMember = householdMemberRepository.findByHouseholdId(oldHousehold.getId());

            householdMember.stream().forEach(menber ->{
                Resident resident = menber.getResident();
                resident.setApartment(null);
            });

            List<Resident> residents = householdMember.stream()
                    .map(HouseholdMember::getResident)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();

            for (Resident resident : residents) {
                resident.setHousehold(null);
                resident.setApartment(null);
            }

            // 3. Xóa HouseholdMember trước
            householdMemberService.deleteByHouseholdId(
                    oldHousehold.getId()
            );

            // 4. Đồng bộ các thay đổi Resident xuống DB
            residentRepository.saveAll(residents);
            residentRepository.flush();

            // 5. Xóa Household cũ
            householdRepository.delete(oldHousehold);
            householdRepository.flush();

        }

        newResident.setApartment(apartment);

        residentRepository.save(newResident);
        residentRepository.flush();

        // 7. Cập nhật trạng thái Apartment
        apartment.setStatus(ApartmentStatus.OWNER_OCCUPIED);
        apartmentRepository.save(apartment);

        // 8. Tạo Household mới cho chủ sở hữu
        addResidentToHousehold(
                apartment.getId(),
                newResident
        );
    }
}
