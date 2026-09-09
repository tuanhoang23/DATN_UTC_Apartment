package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.UseStatus;
import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.dto.request.ChangeOwnerDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.ApartmentOwner;
import com.utc.smartapartment.entity.Household;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.ApartmentOwnerMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iApartmentOwnerService;
import com.utc.smartapartment.service.iHouseholdService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class ApartmentOwnerServiceImpl implements iApartmentOwnerService {

    ResidentRepository residentRepository;
    ApartmentOwnerRepository apartmentOwnerRepository;
    ApartmentOwnerMapper apartmentOwnerMapper;
    ApartmentRepository apartmentRepository;
    iHouseholdService householdService;
    HouseholdRepository householdRepository;
    HouseholdMemberRepository householdMemberRepository;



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
    public ApartmentOwnerDTO addOwnerToApartment(ApartmentOwnerDTO dto, Long id) {
        Resident resident = residentRepository.findById(dto.getResidentId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("khong tim thay cu dan")
                );
        Apartment apartment = apartmentRepository.findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException("khong tim thay can ho")
                );

        ApartmentOwner apartmentOwner = apartmentOwnerMapper.toEntity(dto);

        apartmentOwner.setCreatedAt(LocalDateTime.now());
        apartmentOwner.setStartDate(LocalDate.now());
        apartmentOwner.setResident(resident);
        apartmentOwner.setApartment(apartment);

        ApartmentOwner ownerSave = apartmentOwnerRepository.save(apartmentOwner);

        return apartmentOwnerMapper.toDto(ownerSave);

    }

    @Transactional
    @Override
    public ApartmentOwnerDTO changeOwner(ChangeOwnerDTO dto) throws BadRequestException {
        Apartment apartment = apartmentRepository.findById(dto.getApartmentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy căn hộ: " + dto.getApartmentId()
                        )
                );

        ApartmentOwner currentOwner = apartmentOwnerRepository
                        .findByApartmentIdAndStatus(
                                dto.getApartmentId(),
                                UseStatus.ACTIVE
                        ) .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Căn hộ chưa có chủ sở hữu hiện tại"
                                )
                        );

        Resident newResident = residentRepository.findById(dto.getNewResidentId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy cư dân: " + dto.getNewResidentId()
                        )
                );
        if (currentOwner.getResident().getId()
                .equals(newResident.getId())) {
            throw new BadRequestException("cư dân này đang làm chủ căn hộ");
        }
        Household household = householdRepository
                .findByApartmentId(apartment.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Căn hộ chưa có hộ gia đình"
                        )
                );

        householdMemberRepository
                .findByHouseholdId(household.getId())
                .stream()
                .filter(member ->
                        member.getResident().getId()
                                .equals(newResident.getId())
                )
                .findFirst()
                .orElseThrow(() ->
                        new BadRequestException(
                                "Cư dân mới không thuộc hộ gia đình của căn hộ"
                        )
                );

        currentOwner.setEndDate(dto.getChangeDate());
        currentOwner.setStatus(UseStatus.INACTIVE);

        ApartmentOwner newOwner = new ApartmentOwner();
        newOwner.setApartment(apartment);
        newOwner.setResident(newResident);
        newOwner.setStartDate(dto.getChangeDate());
        newOwner.setEndDate(null);
        newOwner.setStatus(UseStatus.ACTIVE);
        newOwner.setCreatedAt(LocalDateTime.now());

        ApartmentOwner savedOwner =
                apartmentOwnerRepository.save(newOwner);

        householdService.changeHeadApartment(savedOwner);


        return apartmentOwnerMapper.toDto(savedOwner);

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
