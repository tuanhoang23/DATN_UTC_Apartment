package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.VisitorStatus;
import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.dto.VisitorRegistrationDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.BusinessException;
import com.utc.smartapartment.mapper.VisitorMapper;
import com.utc.smartapartment.mapper.VisitorRegistrationMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iUserService;
import com.utc.smartapartment.service.iVisitorRegistrationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class VisitorRegistrationServiceImpl implements iVisitorRegistrationService {

      VisitorRepository visitorRepository;
      VisitorRegistrationRepository visitorRegistrationRepository;
      ApartmentRepository apartmentRepository;
      UserRepository userRepository;
      iUserService userService;
      ResidentRepository residentRepository;
      VisitorRegistrationMapper visitorRegistrationMapper;
      VisitorMapper visitorMapper;

    @Override
    public List<VisitorRegistration> findAll() {
        return visitorRegistrationRepository.findAll();
    }

    @Override
    public Optional<VisitorRegistration> findById(Long id) {
        return visitorRegistrationRepository.findById(id);
    }

    @Override
    public List<VisitorRegistration> findByVisitorId(Long visitorId) {
        return visitorRegistrationRepository.findByVisitorId(visitorId);
    }

    @Override
    public List<VisitorRegistration> findByApartmentId(Long apartmentId) {
        return visitorRegistrationRepository.findByApartmentId(apartmentId);
    }

    @Override
    public List<VisitorRegistration> findByRegisteredBy(Long userId) {
        return visitorRegistrationRepository.findByRegisteredBy(userId);
    }

    @Override
    public VisitorRegistration save(VisitorRegistration registration) {
        return visitorRegistrationRepository.save(registration);
    }

    @Override
    public void deleteById(Long id) {
        visitorRegistrationRepository.deleteById(id);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public VisitorRegistrationDTO create(VisitorRegistrationDTO dto) {
        Users currentUser = userService.getCurrentUser();

        Resident resident = residentRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Người dùng chưa có thông tin cư dân"
                        ));
        Visitor visitor = visitorRepository.findById(dto.getVisitorId())
                .orElseThrow(
                        () -> new BusinessException("chưa tạo thông tin của khách")
                );
        VisitorRegistration registration =
                visitorRegistrationMapper.toEntity(dto);

        registration.setVisitor(visitor);
        registration.setApartment(resident.getApartment());
        registration.setRegisteredBy(currentUser);
        registration.setStatus(VisitorStatus.REGISTERED);
        registration.setAccessCode(generateAccessCode());
        VisitorRegistration saved = visitorRegistrationRepository.save(registration);

        return visitorRegistrationMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public List<VisitorRegistrationDTO> getMyRegistrations() {
        Users currentUser = userService.getCurrentUser();

        return visitorRegistrationRepository
                .findByRegisteredByIdOrderByCreatedAtDesc(
                        currentUser.getId()
                )
                .stream()
                .map(visitorRegistrationMapper::toDto)
                .toList();
    }

    @Override
    public VisitorRegistrationDTO getDetail(Long id) {
        VisitorRegistration registration =
                visitorRegistrationRepository.findById(id)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Không tìm thấy đăng ký khách"
                                ));

        Users currentUser = userService.getCurrentUser();

        if ("RESIDENT".equals(currentUser.getRole().getName())
                && !registration.getRegisteredBy()
                .getId()
                .equals(currentUser.getId())) {

            throw new BadRequestException(
                    "Bạn không có quyền xem đăng ký này"
            );
        }

        return visitorRegistrationMapper.toDto(registration);
    }

    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getAll() {
        return visitorRegistrationRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(visitorRegistrationMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public VisitorRegistrationDTO cancel(Long id) {
        VisitorRegistration registration =
                visitorRegistrationRepository.findById(id)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Không tìm thấy đăng ký khách"
                                ));

        Users currentUser = userService.getCurrentUser();

        if (!registration.getRegisteredBy()
                .getId()
                .equals(currentUser.getId())) {

            throw new BadRequestException(
                    "Bạn không có quyền hủy đăng ký này"
            );
        }

        if (!"REGISTERED".equals(registration.getStatus())) {

            throw new BadRequestException(
                    "Chỉ có đăng ký ở trạng thái REGISTERED mới được hủy"
            );
        }

        registration.setStatus(VisitorStatus.CANCELLED);

        return visitorRegistrationMapper.toDto(registration);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getToday() {

        return visitorRegistrationRepository
                .findByVisitDateOrderByExpectedCheckInAsc(
                        LocalDate.now()
                )
                .stream()
                .map(visitorRegistrationMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getByStatus(String status) {

        return visitorRegistrationRepository
                .findByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(visitorRegistrationMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Override
    public VisitorRegistrationDTO checkIn(Long id) {
        VisitorRegistration registration =
                visitorRegistrationRepository.findById(id)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Không tìm thấy đăng ký khách"
                                ));

        if (!"REGISTERED".equals(registration.getStatus())) {

            throw new BadRequestException(
                    "Chỉ có đăng ký ở trạng thái REGISTERED mới được check-in"
            );
        }

        registration.setStatus(VisitorStatus.CHECKED_IN);
        registration.setActualCheckIn(LocalDateTime.now());

        return visitorRegistrationMapper.toDto(registration);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Override
    public VisitorRegistrationDTO checkOut(Long id) {
        VisitorRegistration registration =
                visitorRegistrationRepository.findById(id)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Không tìm thấy đăng ký khách"
                                ));

        if (!"CHECKED_IN".equals(registration.getStatus())) {

            throw new BadRequestException(
                    "Chỉ có khách đang CHECKED_IN mới được check-out"
            );
        }

        registration.setStatus(VisitorStatus.CHECKED_OUT);
        registration.setActualCheckOut(LocalDateTime.now());

        return visitorRegistrationMapper.toDto(registration);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Override
    public VisitorRegistrationDTO getByAccessCode(String accessCode) {

        VisitorRegistration registration =
                visitorRegistrationRepository
                        .findByAccessCode(accessCode)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Không tìm thấy mã ra vào"
                                ));

        return visitorRegistrationMapper.toDto(registration);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public List<VisitorDTO> getMyVisitors() {
        Users currentUser = userService.getCurrentUser();

        Resident resident = residentRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Người dùng chưa có thông tin cư dân"
                        ));

        Long apartmentId = resident.getApartment().getId();

        return visitorRegistrationRepository
                .findVisitorsByApartmentId(apartmentId)
                .stream()
                .map(visitorMapper::toDto)
                .toList();
    }

    private String generateAccessCode() {

        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase();
    }
}
