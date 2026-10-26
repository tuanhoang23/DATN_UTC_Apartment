package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.ApartmentStatus;
import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.Floor;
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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class ApartmentServiceImpl implements iApartmentService {
    ApartmentRepository apartmentRepository;
    ApartmentMapper apartmentMapper;
    FloorRepository floorRepository;


    @PreAuthorize("hasRole('ADMIN')")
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
//    @Override
//    public List<ApartmentDTO> findAll() {
//        return apartmentRepository.findAllCustomApartmentInfo();
//    }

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
}
