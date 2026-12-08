package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.dto.MyApartmentDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.ApartmentMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.FloorRepository;
import com.utc.smartapartment.service.iApartmentService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class ApartmentServiceImpl implements iApartmentService {
    ApartmentRepository apartmentRepository;
    ApartmentMapper apartmentMapper;
    FloorRepository floorRepository;
    com.utc.smartapartment.service.iUserService userService;
    com.utc.smartapartment.repository.ResidentRepository residentRepository;
    com.utc.smartapartment.repository.ApartmentOwnerRepository apartmentOwnerRepository;
    com.utc.smartapartment.repository.HouseholdMemberRepository householdMemberRepository;


    @PreAuthorize("hasAnyRole('ADMIN', 'SECURITY')")
    @Override
    public Page<ApartmentDTO> findAll(
            String keyword,
            Long buildingId,
            String status,
            Pageable pageable
    ) {
        return apartmentRepository
                .findAllCustomApartmentInfo(
                        keyword,
                        buildingId,
                        status,
                        pageable
                )
                .map(apartmentMapper::toDto);
    }

    @Override
    public List<ApartmentDTO> findByBuildingId(Long buildingId) {
        return apartmentRepository.findCustomInfoByBuildingId(buildingId)
                .stream()
                .map(apartmentMapper::toDto)
                .toList();
    }


    @Override
    public Optional<ApartmentDTO> findById(Long id) {
        return apartmentRepository.findById(id).map(apartmentMapper::toDto);
    }


    @Override
    public Optional<Apartment> findByApartmentCode(String code) {
        return apartmentRepository.findByApartmentCode(code);
    }

    @Override
    public List<Apartment> findByFloorId(Long floorId) {
        return apartmentRepository.findByFloorId(floorId);
    }

    @Override
    public List<Apartment> findByStatus(String status) {
        return apartmentRepository.findByStatus(status);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public ApartmentDTO save(ApartmentDTO apartment) {
        if (apartment == null) {
            throw new IllegalArgumentException("không được để trống thông tin căn hộ");
        }

        Floor floor = floorRepository.findById(apartment.getFloorId()).orElseThrow(() ->
                new ResourceNotFoundException(
                        "không tìm thấy tầng: " + apartment.getFloorId()
                ));;

        Apartment apartmentSave = apartmentMapper.toEntity(apartment);

        apartmentSave.setFloor(floor);


        apartmentSave = apartmentRepository.save(apartmentSave);

        return apartmentMapper.toDto(apartmentSave);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void deleteById(Long id) {
        apartmentRepository.deleteById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public ApartmentDTO update(Long id ,ApartmentDTO apartment) {

        Apartment apartmentUpdate = apartmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy căn hộ: " + id
                        ));




        Long currentFloorId = apartmentUpdate.getFloor().getId();

        apartmentMapper.updateToApartmentEntity(
                apartmentUpdate,
                apartment
        );

        if (apartment.getFloorId() != null &&
                !Objects.equals(apartment.getFloorId(), currentFloorId)) {

            Floor floor = floorRepository.findById(apartment.getFloorId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Không tìm thấy tầng: "
                                            + apartment.getFloorId()
                            ));

            apartmentUpdate.setFloor(floor);
        }

        Apartment saved = apartmentRepository.save(apartmentUpdate);

        return apartmentMapper.toDto(saved);

    }

    @Override
    public ApartmentDTO updateStatus(Long id, ApartmentStatus status) {
        Apartment apartment = apartmentRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Không tìm thấy căn hộ: " + id
                ));
        apartment.setStatus(status);
        return apartmentMapper.toDto(apartmentRepository.save(apartment));
    }

    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    @Transactional(readOnly = true)
    @Override
    public List<MyApartmentDTO> getMyApartments() {
        Users currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            return List.of();
        }

        Resident resident = residentRepository.findByUserId(currentUser.getId()).orElse(null);
        if (resident == null) {
            return List.of();
        }

        List<ApartmentOwner> owners = apartmentOwnerRepository.findByResidentId(resident.getId());
        List<MyApartmentDTO> result = new ArrayList<>();
        Set<Long> processedAptIds = new HashSet<>();

        // Xác định căn hộ đang cư trú: ưu tiên resident.getApartment(), nếu null kiểm tra qua hộ khẩu (household_members)
        Apartment residingApt = resident.getApartment();
        HouseholdMember householdMember = null;
        if (householdMemberRepository != null) {
            try {
                householdMember = householdMemberRepository.findByResidentId(resident.getId());
                if (residingApt == null && householdMember != null && householdMember.getHousehold() != null) {
                    residingApt = householdMember.getHousehold().getApartment();
                }
            } catch (Exception ignored) {
            }
        }
        Long residingAptId = residingApt != null ? residingApt.getId() : null;
        String memberRelationship = householdMember != null && householdMember.getRelationship() != null
                ? householdMember.getRelationship()
                : resident.getRelationship();

        // 1. Quét các căn hộ sở hữu từ bảng apartment_owners
        for (ApartmentOwner ao : owners) {
            if (ao.getStatus() != null && ao.getStatus().name().equalsIgnoreCase("INACTIVE")) {
                continue;
            }
            Apartment apt = ao.getApartment();
            if (apt == null || processedAptIds.contains(apt.getId())) {
                continue;
            }
            processedAptIds.add(apt.getId());

            boolean isLivingHere = (residingAptId != null && residingAptId.equals(apt.getId()))
                    || (apt.getStatus() != null && apt.getStatus() == ApartmentStatus.OWNER_OCCUPIED);

            String roleType = isLivingHere ? "RESIDING" : "RENTED_OUT";

            Floor floor = apt.getFloor();
            String buildingName = floor != null && floor.getBuilding() != null ? floor.getBuilding().getName() : "Chung cư";
            Integer floorNum = floor != null ? floor.getFloorNumber() : null;

            result.add(MyApartmentDTO.builder()
                    .apartmentId(apt.getId())
                    .apartmentCode(apt.getApartmentCode())
                    .buildingName(buildingName)
                    .floorNumber(floorNum)
                    .area(apt.getArea())
                    .numberOfRooms(apt.getNumberOfRooms())
                    .status(apt.getStatus() != null ? apt.getStatus().name() : null)
                    .description(apt.getDescription())
                    .ownershipStatus(ao.getStatus() != null ? ao.getStatus().name() : "ACTIVE")
                    .relationship("Chủ sở hữu")
                    .startDate(ao.getStartDate())
                    .roleType(roleType)
                    .isOwner(true)
                    .isLivingHere(isLivingHere)
                    .canManage(isLivingHere)
                    .build());
        }

        // 2. Nếu căn hộ resident đang ở chưa có trong danh sách sở hữu (ví dụ thuê hoặc thành viên gia đình)
        if (residingApt != null && !processedAptIds.contains(residingApt.getId())) {
            processedAptIds.add(residingApt.getId());
            Floor floor = residingApt.getFloor();
            String buildingName = floor != null && floor.getBuilding() != null ? floor.getBuilding().getName() : "Chung cư";
            Integer floorNum = floor != null ? floor.getFloorNumber() : null;
            String memberOwnershipStatus = residingApt.getStatus() == ApartmentStatus.RENTED ? "TENANT" : "MEMBER";

            result.add(0, MyApartmentDTO.builder()
                    .apartmentId(residingApt.getId())
                    .apartmentCode(residingApt.getApartmentCode())
                    .buildingName(buildingName)
                    .floorNumber(floorNum)
                    .area(residingApt.getArea())
                    .numberOfRooms(residingApt.getNumberOfRooms())
                    .status(residingApt.getStatus() != null ? residingApt.getStatus().name() : null)
                    .description(residingApt.getDescription())
                    .ownershipStatus(memberOwnershipStatus)
                    .relationship(memberRelationship)
                    .roleType("RESIDING")
                    .isOwner(false)
                    .isLivingHere(true)
                    .canManage(true)
                    .build());
        }

        // Ưu tiên đưa căn hộ đang ở (isLivingHere == true) lên đầu danh sách
        result.sort((a, b) -> Boolean.compare(b.isLivingHere(), a.isLivingHere()));

        return result;
    }
}
