package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.entity.Visitor;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.mapper.VisitorMapper;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.repository.VisitorRepository;
import com.utc.smartapartment.service.iUserService;
import com.utc.smartapartment.service.iVisitorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class VisitorServiceImpl implements iVisitorService {
      VisitorRepository visitorRepository;
      VisitorMapper visitorMapper;
      iUserService userService;
      ResidentRepository residentRepository;

    @Override
    public List<Visitor> findAll() {
        return visitorRepository.findAll();
    }

    @Override
    public Optional<Visitor> findById(Long id) {
        return visitorRepository.findById(id);
    }

    @Override
    public Optional<Visitor> findByCitizenId(String citizenId) {
        return visitorRepository.findByCitizenId(citizenId);
    }

    @Override
    public boolean existsByCitizenId(String citizenId) {
        return visitorRepository.existsByCitizenId(citizenId);
    }

    @Override
    public void deleteById(Long id) {
        visitorRepository.deleteById(id);
    }

//    @PreAuthorize("hasRole('RESIDENT')")
//    @Override
//    public List<VisitorDTO> getMyVisitors() {
//        Users user = userService.getCurrentUser();
//
//        Resident resident = residentRepository.findByUserId(user.getId())
//                .orElseThrow(() ->
//                        new BadRequestException("Người dùng chưa có thông tin cư dân")
//                );
//        Long apartmentId = resident.getApartment().getId();
//
//        return visitorRepository
//                .findVisitorsByApartmentId(apartmentId)
//                .stream()
//                .map(visitorMapper::toDto)
//                .toList();
//    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public VisitorDTO create(VisitorDTO visitor) {
        Visitor visitorEntity = visitorMapper.toEntity(visitor);
        return visitorMapper.toDto(visitorRepository.save(visitorEntity)) ;
    }

    @Override
    @Transactional(readOnly = true)
    public VisitorDTO getDetail(Long id) {

        Visitor visitor = visitorRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Không tìm thấy khách"
                        ));

        return visitorMapper.toDto(visitor);
    }

    @Override
    public List<VisitorDTO> getAll() {
        return visitorRepository
                .findAll()
                .stream()
                .map(visitorMapper::toDto)
                .toList();
    }
    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public VisitorDTO update(Long id, VisitorDTO dto) {
        Visitor visitor = visitorRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Không tìm thấy khách"
                        ));

        visitor.setFullName(dto.getFullName());
        visitor.setPhone(dto.getPhone());
        visitor.setCitizenId(dto.getCitizenId());

        return visitorMapper.toDto(visitor);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public void delete(Long id) {
        Visitor visitor = visitorRepository.findById(id)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Không tìm thấy khách"
                        ));

        visitorRepository.delete(visitor);
    }
}
