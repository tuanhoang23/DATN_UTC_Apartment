package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.Enum.UseStatus;
import com.utc.smartapartment.dto.ApartmentOwnerDTO;
import com.utc.smartapartment.dto.request.AddOwnerDTO;
import com.utc.smartapartment.dto.request.ChangeOwnerDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.ApartmentOwner;
import com.utc.smartapartment.entity.Household;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.ApartmentOwnerMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iApartmentOwnerService;
import com.utc.smartapartment.service.iHouseholdService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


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
    public ApartmentOwnerDTO deleteById(Long id) {
       return  null;
    }

    @Override
    public ApartmentOwnerDTO update(Long id, ApartmentOwnerDTO dto) {
        return null;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ApartmentOwnerDTO addOwnerToApartment(AddOwnerDTO dto, Long apartmentId) {
        Resident resident = residentRepository.findById(dto.getResidentId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("không tìm thấy cư dân")
                );
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("không tìm thấy căn hộ")
                );

        Optional<ApartmentOwner> existingOwner =
                apartmentOwnerRepository.findByApartmentIdAndStatus(apartmentId,UseStatus.ACTIVE);

        if (existingOwner.isPresent()) {
            throw new BusinessException(
                    "Căn hộ đã có chủ sở hữu"
            );
        }
        
        ApartmentStatus targetStatus = ApartmentStatus.OWNER_OCCUPIED;
        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            try {
                targetStatus = ApartmentStatus.valueOf(dto.getStatus().trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {
                targetStatus = ApartmentStatus.OWNER_OCCUPIED;
            }
        }

        ApartmentOwner apartmentOwner = new ApartmentOwner();
        apartmentOwner.setApartment(apartment);
        apartmentOwner.setResident(resident);
        apartmentOwner.setCreatedAt(LocalDateTime.now());
        apartmentOwner.setStartDate(LocalDate.now());
        apartmentOwner.setStatus(UseStatus.ACTIVE);

        apartment.setStatus(targetStatus);
        apartmentRepository.save(apartment);

        ApartmentOwner ownerSave = apartmentOwnerRepository.save(apartmentOwner);

        // Chỉ tạo Hộ gia đình và thành viên cư trú nếu chủ sở hữu thực sự vào sinh sống (OWNER_OCCUPIED)
        if (targetStatus == ApartmentStatus.OWNER_OCCUPIED) {
            Optional<Household> existingHousehold = householdRepository.findByApartmentId(apartmentId);
            if (existingHousehold.isEmpty()) {
                householdService.addResidentToHousehold(apartmentId, resident);
            }
            resident.setApartment(apartment);
            residentRepository.save(resident);
        }

        return apartmentOwnerMapper.toDto(ownerSave);

    }

    @PreAuthorize("hasRole('ADMIN')")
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

        boolean isResidentInApartment =
                newResident.getApartment() != null
                        && newResident.getApartment().getId()
                        .equals(apartment.getId());

        currentOwner.setEndDate(LocalDate.now());
        currentOwner.setStatus(UseStatus.INACTIVE);

        ApartmentOwner newOwner = new ApartmentOwner();
        newOwner.setApartment(apartment);
        newOwner.setResident(newResident);
        newOwner.setStartDate(LocalDate.now());
        newOwner.setEndDate(null);
        newOwner.setStatus(UseStatus.ACTIVE);
        newOwner.setCreatedAt(LocalDateTime.now());

        ApartmentOwner savedOwner =
                apartmentOwnerRepository.save(newOwner);


        if(isResidentInApartment){
            householdService.changeHeadApartment(savedOwner);
        }else {
            householdService.changeHouseholdWhenNewOwnerOutside(savedOwner.getApartment(),savedOwner.getResident());
        }

        if (dto.getStatus() != null && !dto.getStatus().isBlank()) {
            try {
                ApartmentStatus targetStatus = ApartmentStatus.valueOf(dto.getStatus().trim().toUpperCase());
                apartment.setStatus(targetStatus);
                apartmentRepository.save(apartment);
            } catch (IllegalArgumentException ignored) {
            }
        }

        return apartmentOwnerMapper.toDto(savedOwner);

    }


}
