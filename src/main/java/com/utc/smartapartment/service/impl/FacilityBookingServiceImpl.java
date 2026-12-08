package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.NotificationType;
import com.utc.smartapartment.dto.FacilityBookingDTO;
import com.utc.smartapartment.entity.Facility;
import com.utc.smartapartment.entity.FacilityBooking;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.FacilityBookingMapper;
import com.utc.smartapartment.repository.FacilityBookingRepository;
import com.utc.smartapartment.repository.FacilityRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.service.iFacilityBookingService;
import com.utc.smartapartment.service.iNotificationService;
import com.utc.smartapartment.service.iUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FacilityBookingServiceImpl implements iFacilityBookingService {

    FacilityBookingRepository repository;
    FacilityRepository facilityRepository;
    ResidentRepository residentRepository;
    iUserService userService;
    FacilityBookingMapper facilityBookingMapper;
    iNotificationService notificationService;

    @Override
    public List<FacilityBooking> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<FacilityBooking> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<FacilityBooking> findByFacilityId(Long facilityId) {
        return repository.findByFacilityId(facilityId);
    }

    @Override
    public List<FacilityBooking> findByResidentId(Long residentId) {
        return repository.findByResidentId(residentId);
    }

    @Override
    public List<FacilityBooking> findByBookingDate(LocalDate bookingDate) {
        return repository.findByBookingDate(bookingDate);
    }

    @Override
    public FacilityBooking save(FacilityBooking booking) {
        return repository.save(booking);
    }

    @Override
    public void deleteById(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Không tìm thấy đơn đặt chỗ có ID: " + id);
        }
        repository.deleteById(id);
    }

    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    @Override
    public List<FacilityBookingDTO> getMyBookings() {
        Users currentUser = userService.getCurrentUser();
        Resident resident = residentRepository.findByUserId(currentUser.getId()).orElse(null);
        if (resident == null) {
            return List.of();
        }
        List<FacilityBooking> list = repository.findByResidentIdOrderByDateDesc(resident.getId());
        return list.stream()
                .map(b -> enrichDTO(facilityBookingMapper.toDTO(b), b))
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    @Transactional
    @Override
    public FacilityBookingDTO createBooking(FacilityBookingDTO dto) {
        if (dto.getFacilityId() == null) {
            throw new BadRequestException("Vui lòng chọn tiện ích cần đặt chỗ");
        }
        if (dto.getBookingDate() == null || dto.getStartTime() == null || dto.getEndTime() == null) {
            throw new BadRequestException("Vui lòng chọn ngày và khung giờ đặt chỗ");
        }
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new BadRequestException("Giờ kết thúc phải sau giờ bắt đầu");
        }

        // 1. Kiểm tra ngày đặt không được ở quá khứ
        LocalDate today = LocalDate.now();
        if (dto.getBookingDate().isBefore(today)) {
            throw new BadRequestException("Ngày đặt chỗ không được ở quá khứ");
        }

        // 2. Nếu đặt trong ngày hôm nay, giờ bắt đầu không được ở quá khứ
        if (dto.getBookingDate().isEqual(today) && dto.getStartTime().isBefore(java.time.LocalTime.now())) {
            throw new BadRequestException("Giờ bắt đầu không được ở quá khứ so với thời điểm hiện tại");
        }

        Users currentUser = userService.getCurrentUser();
        boolean isAdmin = currentUser.getRole() != null && currentUser.getRole().getName().contains("ADMIN");
        Resident resident;
        if (isAdmin && dto.getResidentId() != null) {
            resident = residentRepository.findById(dto.getResidentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ cư dân ID: " + dto.getResidentId()));
        } else {
            resident = residentRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Tài khoản chưa được liên kết với hồ sơ cư dân"));
        }

        Facility facility = facilityRepository.findById(dto.getFacilityId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tiện ích ID: " + dto.getFacilityId()));

        // 3. Kiểm tra trạng thái tiện ích
        if (facility.getStatus() != null && !facility.getStatus().equalsIgnoreCase("ACTIVE")) {
            throw new BadRequestException("Tiện ích '" + facility.getName() + "' hiện không hoạt động hoặc đang bảo trì");
        }

        // 4. Kiểm tra giờ mở cửa và đóng cửa của tiện ích
        if (facility.getOpeningTime() != null && dto.getStartTime().isBefore(facility.getOpeningTime())) {
            throw new BadRequestException("Giờ bắt đầu (" + dto.getStartTime() + ") sớm hơn giờ mở cửa của tiện ích (" + facility.getOpeningTime() + ")");
        }
        if (facility.getClosingTime() != null && dto.getEndTime().isAfter(facility.getClosingTime())) {
            throw new BadRequestException("Giờ kết thúc (" + dto.getEndTime() + ") muộn hơn giờ đóng cửa của tiện ích (" + facility.getClosingTime() + ")");
        }

        // 5. Kiểm tra trùng lịch đặt chỗ (Overlapping)
        List<FacilityBooking> overlapping = repository.findOverlappingBookings(
                dto.getFacilityId(),
                dto.getBookingDate(),
                dto.getStartTime(),
                dto.getEndTime(),
                null
        );
        if (!overlapping.isEmpty()) {
            FacilityBooking conflict = overlapping.get(0);
            throw new BadRequestException("Khung giờ bạn chọn (" + dto.getStartTime() + " - " + dto.getEndTime() + 
                    ") đã có người đặt trước (" + conflict.getStartTime() + " - " + conflict.getEndTime() + "). Vui lòng chọn khung giờ khác!");
        }

        FacilityBooking booking = new FacilityBooking();
        booking.setFacility(facility);
        booking.setResident(resident);
        booking.setBookingDate(dto.getBookingDate());
        booking.setStartTime(dto.getStartTime());
        booking.setEndTime(dto.getEndTime());
        String initialStatus = "PENDING";
        if (isAdmin) {
            if (dto.getStatus() != null && ("PENDING".equalsIgnoreCase(dto.getStatus()) || "CONFIRMED".equalsIgnoreCase(dto.getStatus()))) {
                initialStatus = dto.getStatus().toUpperCase();
            } else {
                initialStatus = "CONFIRMED";
            }
        }
        booking.setStatus(initialStatus);
        booking.setNote(dto.getNote());

        FacilityBooking saved = repository.save(booking);

        try {
            if (!isAdmin) {
                String residentName = resident.getFullName() != null ? resident.getFullName() : currentUser.getFullName();
                String title = "Đơn đặt tiện ích mới: " + facility.getName();
                String content = "Cư dân " + (residentName != null ? residentName : "trong tòa")
                        + " vừa đặt tiện ích \"" + facility.getName() + "\" vào ngày " + saved.getBookingDate()
                        + " (" + saved.getStartTime() + " - " + saved.getEndTime() + "). Vui lòng kiểm tra và duyệt lịch.";
                notificationService.sendToAdmins(title, content, NotificationType.SYSTEM);
            } else if (resident.getUser() != null) {
                String title = "Lịch đặt tiện ích mới: " + facility.getName();
                String content = "Ban quản lý đã tạo lịch đặt tiện ích \"" + facility.getName() + "\" cho bạn vào ngày " + saved.getBookingDate()
                        + " (" + saved.getStartTime() + " - " + saved.getEndTime() + ").";
                notificationService.sendToUser(resident.getUser().getId(), title, content, NotificationType.SYSTEM);
            }
        } catch (Exception ignored) {}

        return enrichDTO(facilityBookingMapper.toDTO(saved), saved);
    }

    @PreAuthorize("hasAnyRole('RESIDENT', 'ADMIN')")
    @Transactional
    @Override
    public void cancelBooking(Long id) {
        FacilityBooking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đặt chỗ có ID: " + id));

        Users currentUser = userService.getCurrentUser();
        boolean isAdmin = currentUser.getRole() != null && currentUser.getRole().getName().contains("ADMIN");
        boolean isOwner = booking.getResident() != null
                && booking.getResident().getUser() != null
                && booking.getResident().getUser().getId().equals(currentUser.getId());

        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền hủy đơn đặt chỗ này");
        }

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus()) || "REJECTED".equalsIgnoreCase(booking.getStatus())) {
            throw new BadRequestException("Đơn đặt chỗ này đã ở trạng thái đã hủy hoặc từ chối");
        }

        booking.setStatus("CANCELLED");
        repository.save(booking);

        try {
            if (!isAdmin) {
                String facName = booking.getFacility() != null ? booking.getFacility().getName() : "tiện ích";
                String title = "Đơn đặt tiện ích đã bị hủy: " + facName;
                String content = "Cư dân đã hủy lịch đặt " + facName + " ngày " + booking.getBookingDate() + ".";
                notificationService.sendToAdmins(title, content, NotificationType.SYSTEM);
            }
        } catch (Exception ignored) {}
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<FacilityBookingDTO> getAllBookings() {
        return repository.findAllOrderByDateDesc().stream()
                .map(b -> enrichDTO(facilityBookingMapper.toDTO(b), b))
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public void changeBookingStatus(Long id, String status) {
        FacilityBooking booking = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đặt chỗ ID: " + id));

        String upperStatus = status != null ? status.trim().toUpperCase() : "CONFIRMED";
        if ("APPROVED".equals(upperStatus)) {
            upperStatus = "CONFIRMED";
        }
        booking.setStatus(upperStatus);
        repository.save(booking);

        try {
            if (booking.getResident() != null && booking.getResident().getUser() != null) {
                Long userId = booking.getResident().getUser().getId();
                String facName = booking.getFacility() != null ? booking.getFacility().getName() : "tiện ích";
                String statusVi = "CONFIRMED".equalsIgnoreCase(upperStatus) ? "đã được phê duyệt"
                        : "REJECTED".equalsIgnoreCase(upperStatus) ? "bị từ chối"
                        : "CANCELLED".equalsIgnoreCase(upperStatus) ? "đã bị hủy"
                        : "chuyển sang " + upperStatus;
                String title = "Kết quả đặt tiện ích: " + facName;
                String content = "Lịch đặt " + facName + " ngày " + booking.getBookingDate()
                        + " (" + booking.getStartTime() + " - " + booking.getEndTime() + ") của bạn " + statusVi + ".";
                notificationService.sendToUser(userId, title, content, NotificationType.SYSTEM);
            }
        } catch (Exception ignored) {}
    }

    @Override
    public List<FacilityBookingDTO> getBusySlots(Long facilityId, LocalDate date) {
        if (facilityId == null || date == null) {
            return List.of();
        }
        return repository.findActiveBookingsByFacilityAndDate(facilityId, date).stream()
                .map(b -> enrichDTO(facilityBookingMapper.toDTO(b), b))
                .toList();
    }

    private FacilityBookingDTO enrichDTO(FacilityBookingDTO dto, FacilityBooking booking) {
        if (dto == null || booking == null) return dto;
        if (booking.getStartTime() != null && booking.getEndTime() != null) {
            long minutes = Duration.between(booking.getStartTime(), booking.getEndTime()).toMinutes();
            double hours = Math.round((minutes / 60.0) * 100.0) / 100.0;
            dto.setDurationHours(hours);
            BigDecimal unitFee = booking.getFacility() != null && booking.getFacility().getFee() != null
                    ? booking.getFacility().getFee()
                    : java.math.BigDecimal.ZERO;
            dto.setTotalAmount(unitFee.multiply(java.math.BigDecimal.valueOf(hours)));
        }
        return dto;
    }
}
