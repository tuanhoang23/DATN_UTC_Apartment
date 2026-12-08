package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.NotificationType;
import com.utc.smartapartment.Enum.VehicleStatus;
import com.utc.smartapartment.Enum.VehicleType;
import com.utc.smartapartment.dto.VehicleDTO;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.entity.Vehicle;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.VehicleMapper;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.repository.VehicleRepository;
import com.utc.smartapartment.service.iNotificationService;
import com.utc.smartapartment.service.iUserService;
import com.utc.smartapartment.service.iVehicleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class VehicleServiceImpl implements iVehicleService {
    VehicleRepository vehicleRepository;
    ResidentRepository residentRepository;
    VehicleMapper vehicleMapper;
    iUserService userService;
    iNotificationService notificationService;

    @NonFinal
    @Value("${apartment.pricing.parking-fee.car:1200000}")
    BigDecimal carParkingFee;

    @NonFinal
    @Value("${apartment.pricing.parking-fee.motorbike:100000}")
    BigDecimal motorbikeParkingFee;

    @NonFinal
    @Value("${apartment.pricing.parking-fee.electric-bike:50000}")
    BigDecimal electricBikeParkingFee;

    @NonFinal
    @Value("${apartment.pricing.parking-fee.bicycle:50000}")
    BigDecimal bicycleParkingFee;


    @PreAuthorize("hasRole('RESIDENT')")
    @Transactional
    @Override
    public VehicleDTO registerVehicle(VehicleDTO dto) {
        Users users = userService.getCurrentUser();
        Resident resident = residentRepository.findByUserId(users.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản chưa được liên kết với hồ sơ cư dân"));

        validateLicensePlate(dto.getLicensePlate(), null);

        Vehicle vehicle = vehicleMapper.toEntity(dto);
        vehicle.setResident(resident);
        vehicle.setLicensePlate(formatPlate(dto.getLicensePlate()));
        vehicle.setStatus(dto.getStatus() != null ? dto.getStatus() : VehicleStatus.PENDING);
        vehicle.setRegisteredAt(LocalDateTime.now());

        Vehicle saved = vehicleRepository.save(vehicle);

        try {
            String residentName = resident.getFullName() != null ? resident.getFullName() : users.getFullName();
            String aptCode = resident.getApartment() != null ? resident.getApartment().getApartmentCode() : "";
            String title = "Đăng ký xe mới: " + saved.getLicensePlate();
            String content = "Cư dân " + (residentName != null ? residentName : "trong tòa")
                    + (aptCode.isEmpty() ? "" : " (Căn hộ " + aptCode + ")")
                    + " vừa gửi yêu cầu đăng ký phương tiện " + saved.getLicensePlate()
                    + " (" + (saved.getBrand() != null ? saved.getBrand() : "") + "). Vui lòng kiểm tra và xét duyệt.";
            notificationService.sendToAdmins(title, content, NotificationType.VISITOR);
        } catch (Exception ignored) {}

        return vehicleMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public VehicleDTO createByAdmin(VehicleDTO dto) {
        if(dto.getResidentId() == null){
            throw new BadRequestException("Vui lòng chọn cư dân đăng kí xe");
        }

        Resident resident = residentRepository.findById(dto.getResidentId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân có ID: " + dto.getResidentId()));

        validateLicensePlate(dto.getLicensePlate(),null);
        Vehicle vehicle = vehicleMapper.toEntity(dto);
        vehicle.setResident(resident);
        vehicle.setLicensePlate(formatPlate(dto.getLicensePlate()));
        vehicle.setStatus(dto.getStatus() != null ? dto.getStatus() : VehicleStatus.ACTIVE);
        vehicle.setRegisteredAt(LocalDateTime.now());

        Vehicle saved = vehicleRepository.save(vehicle);

        try {
            if (resident.getUser() != null) {
                String title = "Đăng ký xe thành công: " + saved.getLicensePlate();
                String content = "Ban quản lý đã thêm phương tiện biển số " + saved.getLicensePlate() + " vào danh sách phương tiện của bạn.";
                notificationService.sendToUser(resident.getUser().getId(), title, content, NotificationType.VISITOR);
            }
        } catch (Exception ignored) {}

        return vehicleMapper.toDto(saved);
    }


    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public VehicleDTO update(Long id, VehicleDTO dto) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phương tiện có ID: " + id));

        if (dto.getLicensePlate() != null) {
            validateLicensePlate(dto.getLicensePlate(), id);
            vehicle.setLicensePlate(formatPlate(dto.getLicensePlate()));
        }
        if (dto.getVehicleType() != null) vehicle.setVehicleType(dto.getVehicleType());
        if (dto.getBrand() != null) vehicle.setBrand(dto.getBrand());
        if (dto.getColor() != null) vehicle.setColor(dto.getColor());
        if (dto.getStatus() != null) vehicle.setStatus(dto.getStatus());

        // if đổi chủ xe sang cư dân khác
        if (dto.getResidentId() != null && !dto.getResidentId().equals(vehicle.getResident().getId())) {
            Resident newResident = residentRepository.findById(dto.getResidentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cư dân mới có ID: " + dto.getResidentId()));
            vehicle.setResident(newResident);
        }
        Vehicle updated = vehicleRepository.save(vehicle);
        return vehicleMapper.toDto(updated);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    @Transactional(readOnly = true)
    public VehicleDTO getById(Long id) {
        Users currentUser = userService.getCurrentUser();
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phương tiện có ID: " + id));

        String roleName = currentUser.getRole() != null ? currentUser.getRole().getName() : "";
        boolean isStaff = "ADMIN".equalsIgnoreCase(roleName) || "ROLE_ADMIN".equalsIgnoreCase(roleName)
                || "SECURITY".equalsIgnoreCase(roleName) || "ROLE_SECURITY".equalsIgnoreCase(roleName);

        boolean isOwner = vehicle.getResident().getUser() != null
                && vehicle.getResident().getUser().getId().equals(currentUser.getId());
        if (!isStaff && !isOwner) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không có quyền xem thông tin phương tiện này");
        }
        return vehicleMapper.toDto(vehicle);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    @Transactional(readOnly = true)
    public List<VehicleDTO> getMyVehicles() {
        Users users = userService.getCurrentUser();
        Resident resident = residentRepository.findByUserId(users.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản chưa được liên kết với cư dân"));

        List<Vehicle> vehicles = vehicleRepository.findByResidentId(resident.getId());

        return vehicles.stream().map(vehicleMapper::toDto).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    @Transactional(readOnly = true)
    public List<VehicleDTO> getByApartmentId(Long apartmentId) {
        List<Vehicle> list = vehicleRepository.findByApartmentId(apartmentId);
        return list.stream().map(vehicleMapper::toDto).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SECURITY')")
    @Override
    @Transactional(readOnly = true)
    public Page<VehicleDTO> getAllVehicles(String keyword, VehicleType vehicleType, VehicleStatus  status, Long apartmentId, Pageable pageable) {
        String cleanKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        Page<Vehicle> page = vehicleRepository.searchVehicles(cleanKeyword, vehicleType, status, apartmentId, pageable);
        return page.map(vehicleMapper::toDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @Transactional
    public void changeStatus(Long id, VehicleStatus status) {
        if (status == null) {
            throw new BadRequestException("Trạng thái không được để trống");
        }
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phương tiện có ID: " + id));
        vehicle.setStatus(status);
        vehicleRepository.save(vehicle);

        try {
            if (vehicle.getResident() != null && vehicle.getResident().getUser() != null) {
                Long userId = vehicle.getResident().getUser().getId();
                String statusStr = status == VehicleStatus.ACTIVE ? "được phê duyệt thành công"
                        : status == VehicleStatus.REJECTED ? "bị từ chối"
                        : "chuyển sang trạng thái " + status.name();
                String title = "Kết quả xét duyệt thẻ xe: " + vehicle.getLicensePlate();
                String content = "Yêu cầu đăng ký phương tiện biển số " + vehicle.getLicensePlate()
                        + " của bạn đã " + statusStr + ".";
                notificationService.sendToUser(userId, title, content, NotificationType.VISITOR);
            }
        } catch (Exception ignored) {}
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    @Transactional
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy phương tiện có ID: " + id);
        }
        vehicleRepository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT')")
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateMonthlyParkingFee(Long apartmentId) {
        List<Vehicle> vehicles = vehicleRepository.findByApartmentId(apartmentId);
        BigDecimal total = BigDecimal.ZERO;
        for (Vehicle v : vehicles) {
            if (v.getStatus() == VehicleStatus.ACTIVE && v.getVehicleType() != null) {
                switch (v.getVehicleType()) {
                    case CAR -> total = total.add(carParkingFee != null ? carParkingFee : BigDecimal.valueOf(1200000));
                    case MOTORBIKE -> total = total.add(motorbikeParkingFee != null ? motorbikeParkingFee : BigDecimal.valueOf(100000));
                    case ELECTRIC_BIKE -> total = total.add(electricBikeParkingFee != null ? electricBikeParkingFee : BigDecimal.valueOf(50000));
                    case BICYCLE -> total = total.add(bicycleParkingFee != null ? bicycleParkingFee : BigDecimal.valueOf(50000));
                    default -> total = total.add(motorbikeParkingFee != null ? motorbikeParkingFee : BigDecimal.valueOf(100000));
                }
            }
        }
        return total;
    }


    private String formatPlate(String plate) {
        return plate == null ? "" : plate.trim().toUpperCase().replaceAll("\\s+", "");
    }
    private void validateLicensePlate(String licensePlate, Long currentVehicleId) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new BadRequestException("Biển số xe không được để trống");
        }
        String plate = formatPlate(licensePlate);
        if (currentVehicleId == null) {
            if (vehicleRepository.existsByLicensePlate(plate)) {
                throw new BadRequestException("Biển số xe '" + plate + "' đã tồn tại trong hệ thống");
            }
        } else {

            if (vehicleRepository.existsByLicensePlateAndIdNot(plate, currentVehicleId)) {
                throw new BadRequestException("Biển số xe '" + plate + "' đã thuộc về một phương tiện khác");
            }
        }
    }
}
