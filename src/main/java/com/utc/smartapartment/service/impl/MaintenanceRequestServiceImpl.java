package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.MaintenancePriority;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import com.utc.smartapartment.dto.MaintenanceRequestDTO;
import com.utc.smartapartment.entity.Apartment;
import com.utc.smartapartment.entity.MaintenanceRequest;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.MaintenanceRequestMapper;
import com.utc.smartapartment.repository.ApartmentRepository;
import com.utc.smartapartment.repository.MaintenanceRequestRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.service.iMaintenanceRequestService;
import com.utc.smartapartment.service.iNotificationService;
import com.utc.smartapartment.service.iUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class MaintenanceRequestServiceImpl implements iMaintenanceRequestService {

      MaintenanceRequestRepository maintenanceRequestRepository;
      MaintenanceRequestMapper maintenanceRequestMapper;
      iUserService userService;
      ResidentRepository residentRepository;
      ApartmentRepository apartmentRepository;
      iNotificationService notificationService;

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT')")
    @Transactional
    @Override
    public MaintenanceRequestDTO create(MaintenanceRequestDTO dto) {
        Users currentUser = userService.getCurrentUser();
        boolean isAdmin = currentUser.getRole() != null && "ADMIN".equalsIgnoreCase(currentUser.getRole().getName());

        Apartment apartment;
        if (isAdmin) {
            if (dto.getApartmentId() == null) {
                throw new BadRequestException("Vui lòng chọn căn hộ cần bảo trì / sửa chữa");
            }
            apartment = apartmentRepository.findById(dto.getApartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy căn hộ có ID: " + dto.getApartmentId()));
        } else {
            Resident resident = residentRepository
                    .findByUserId(currentUser.getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Tài khoản chưa liên kết với cư dân"
                            )
                    );

            apartment = resident.getApartment();

            if (apartment == null) {
                throw new BadRequestException(
                        "Cư dân hiện chưa thuộc căn hộ nào"
                );
            }
        }

        MaintenanceRequest request =
                maintenanceRequestMapper.toEntity(dto);

        request.setCreatedBy(currentUser);
        request.setApartment(apartment);
        request.setStatus(MaintenanceStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());
        request.setCompletedAt(null);

        MaintenanceRequest saved =
                maintenanceRequestRepository.save(request);

        return maintenanceRequestMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public List<MaintenanceRequestDTO> getMyRequests() {
        Users currentUser = userService.getCurrentUser();

        List<MaintenanceRequest> request = maintenanceRequestRepository.findByCreatedById(currentUser.getId());
        return request.stream().map(maintenanceRequestMapper::toDto).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT')")
    @Override
    public MaintenanceRequestDTO getDetail(Long id) {
        Users currentUser = userService.getCurrentUser();

        MaintenanceRequest request = maintenanceRequestRepository
                .findById(
                        id
                ) .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy yêu cầu sửa chữa"
                        )
                );

        boolean isAdmin = currentUser.getRole()
                .getName()
                .equals("ADMIN");

        boolean isOwner = request.getCreatedBy()
                .getId()
                .equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException(
                    "Bạn không có quyền xem yêu cầu này"
            );
        }

        return maintenanceRequestMapper.toDto(request);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Transactional
    @Override
    public MaintenanceRequestDTO cancel(Long id) {
        Users currentUser = userService.getCurrentUser();

        MaintenanceRequest request = maintenanceRequestRepository
                .findByIdAndCreatedById(
                        id, currentUser.getId()
                ) .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy yêu cầu sửa chữa"
                        )
                );

        if(request.getStatus() != MaintenanceStatus.PENDING){
            throw new BadRequestException(
                    "Chỉ có thể hủy yêu cầu đang chờ xử lý"
            );
        }

        request.setStatus(MaintenanceStatus.CANCELLED);

        MaintenanceRequest saved =
                maintenanceRequestRepository.save(request);

        return maintenanceRequestMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<MaintenanceRequestDTO> getAll() {
        return maintenanceRequestRepository
                .findAll()
                .stream()
                .map(maintenanceRequestMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<MaintenanceRequestDTO> getByStatus(MaintenanceStatus status) {
        return maintenanceRequestRepository
                .findByStatus(status)
                .stream()
                .map(maintenanceRequestMapper::toDto)
                .toList();
    }

    @Override
    public List<MaintenanceRequestDTO> filterByPriority(MaintenancePriority priority) {
        return maintenanceRequestRepository
                .fillterByPriority(priority)
                .stream()
                .map(maintenanceRequestMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public MaintenanceRequestDTO approve(Long id) {

        MaintenanceRequest request =
                maintenanceRequestRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy yêu cầu sửa chữa"
                                )
                        );

        if (request.getStatus() != MaintenanceStatus.PENDING) {
            throw new BadRequestException(
                    "Yêu cầu không ở trạng thái chờ xử lý"
            );
        }

        request.setStatus(MaintenanceStatus.APPROVED);

        MaintenanceRequest saved =
                maintenanceRequestRepository.save(request);

        notificationService.sendToUser(
                request.getCreatedBy().getId(),
                "Yêu cầu sửa chữa đã được tiếp nhận",
                "Yêu cầu \"" + request.getTitle()
                        + "\" đã được tiếp nhận."
        );

        return maintenanceRequestMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public MaintenanceRequestDTO reject(Long id) {

        MaintenanceRequest request =
                maintenanceRequestRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy yêu cầu sửa chữa"
                                )
                        );

        if (request.getStatus() != MaintenanceStatus.PENDING) {
            throw new BadRequestException(
                    "Chỉ có thể từ chối yêu cầu đang chờ xử lý"
            );
        }

        request.setStatus(MaintenanceStatus.REJECTED);

        MaintenanceRequest saved =
                maintenanceRequestRepository.save(request);

        notificationService.sendToUser(
                request.getCreatedBy().getId(),
                "Yêu cầu sửa chữa bị từ chối",
                "Yêu cầu \"" + request.getTitle()
                        + "\" đã bị từ chối."
        );

        return maintenanceRequestMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public MaintenanceRequestDTO startProgress(Long id) {

        MaintenanceRequest request =
                maintenanceRequestRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy yêu cầu sửa chữa"
                                )
                        );

        if (request.getStatus() != MaintenanceStatus.APPROVED) {
            throw new BadRequestException(
                    "Yêu cầu phải được tiếp nhận trước khi xử lý"
            );
        }

        request.setStatus(MaintenanceStatus.IN_PROGRESS);

        MaintenanceRequest saved =
                maintenanceRequestRepository.save(request);

        notificationService.sendToUser(
                request.getCreatedBy().getId(),
                "Đang xử lý yêu cầu sửa chữa",
                "Yêu cầu \"" + request.getTitle()
                        + "\" đang được xử lý."
        );

        return maintenanceRequestMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public MaintenanceRequestDTO complete(Long id) {

        MaintenanceRequest request =
                maintenanceRequestRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy yêu cầu sửa chữa"
                                )
                        );

        if (request.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new BadRequestException(
                    "Yêu cầu chưa ở trạng thái đang xử lý"
            );
        }

        request.setStatus(MaintenanceStatus.COMPLETED);
        request.setCompletedAt(LocalDateTime.now());

        MaintenanceRequest saved =
                maintenanceRequestRepository.save(request);

        notificationService.sendToUser(
                request.getCreatedBy().getId(),
                "Yêu cầu sửa chữa đã hoàn thành",
                "Yêu cầu \"" + request.getTitle()
                        + "\" đã được xử lý hoàn thành."
        );

        return maintenanceRequestMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public void delete(Long id) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu sửa chữa"));
        maintenanceRequestRepository.delete(request);
    }
}
