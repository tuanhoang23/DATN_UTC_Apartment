package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.NotificationType;
import com.utc.smartapartment.Enum.VisitorStatus;
import com.utc.smartapartment.dto.VisitorDTO;
import com.utc.smartapartment.dto.VisitorRegistrationDTO;
import com.utc.smartapartment.entity.*;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.mapper.VisitorMapper;
import com.utc.smartapartment.mapper.VisitorRegistrationMapper;
import com.utc.smartapartment.repository.*;
import com.utc.smartapartment.service.iNotificationService;
import com.utc.smartapartment.service.iUserService;
import com.utc.smartapartment.service.iVisitorRegistrationService;
import com.utc.smartapartment.ultils.QRCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VisitorRegistrationServiceImpl implements iVisitorRegistrationService {

    VisitorRepository visitorRepository;
    VisitorRegistrationRepository visitorRegistrationRepository;
    ApartmentRepository apartmentRepository;
    UserRepository userRepository;
    iUserService userService;
    ResidentRepository residentRepository;
    VisitorRegistrationMapper visitorRegistrationMapper;
    VisitorMapper visitorMapper;
    iNotificationService notificationService;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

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
    @Transactional
    @Override
    public VisitorRegistrationDTO create(VisitorRegistrationDTO dto) {
        Users currentUser = userService.getCurrentUser();

        Resident resident = residentRepository
                .findByUserId(currentUser.getId())
                .orElseThrow(() ->
                        new BadRequestException(
                                "Người dùng chưa có thông tin cư dân liên kết với căn hộ"
                        ));

        Visitor visitor;
        if (dto.getVisitorId() != null) {
            visitor = visitorRepository.findById(dto.getVisitorId())
                    .orElseThrow(() -> new BadRequestException("Không tìm thấy thông tin khách"));
        } else {
            String phone = dto.getVisitorPhone() != null ? dto.getVisitorPhone().trim() : null;
            String name = dto.getVisitorName() != null ? dto.getVisitorName().trim() : null;

            if (name == null || name.isBlank()) {
                throw new BadRequestException("Vui lòng nhập họ và tên khách đến thăm");
            }
            if (phone == null || phone.isBlank()) {
                throw new BadRequestException("Vui lòng nhập số điện thoại của khách");
            }

            Optional<Visitor> existingVisitor = visitorRepository.findByPhone(phone);
            if (existingVisitor.isPresent()) {
                visitor = existingVisitor.get();
                visitor.setFullName(name);
                if (dto.getVisitorCitizenId() != null && !dto.getVisitorCitizenId().isBlank()) {
                    visitor.setCitizenId(dto.getVisitorCitizenId().trim());
                }
                visitor = visitorRepository.save(visitor);
            } else {
                visitor = Visitor.builder()
                        .fullName(name)
                        .phone(phone)
                        .citizenId(dto.getVisitorCitizenId() != null ? dto.getVisitorCitizenId().trim() : null)
                        .build();
                visitor = visitorRepository.save(visitor);
            }
        }

        VisitorRegistration registration = visitorRegistrationMapper.toEntity(dto);
        registration.setVisitor(visitor);
        registration.setApartment(resident.getApartment());
        registration.setRegisteredBy(currentUser);
        registration.setStatus(VisitorStatus.REGISTERED);
        registration.setAccessCode(generateAccessCode());
        if (dto.getVisitDate() != null) {
            registration.setVisitDate(dto.getVisitDate());
        } else {
            registration.setVisitDate(LocalDate.now());
        }

        VisitorRegistration saved = visitorRegistrationRepository.save(registration);
        VisitorRegistrationDTO result = visitorRegistrationMapper.toDto(saved);
        attachQrCode(result, saved.getAccessCode());
        return result;
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getMyRegistrations() {
        Users currentUser = userService.getCurrentUser();

        return visitorRegistrationRepository
                .findByRegisteredByIdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(reg -> {
                    VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(reg);
                    attachQrCode(dto, reg.getAccessCode());
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VisitorRegistrationDTO getDetail(Long id) {
        VisitorRegistration registration = visitorRegistrationRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy thông tin đăng ký khách"));

        Users currentUser = userService.getCurrentUser();
        String roleName = currentUser.getRole() != null ? currentUser.getRole().getName() : "";

        if ("RESIDENT".equalsIgnoreCase(roleName)
                && registration.getRegisteredBy() != null
                && !registration.getRegisteredBy().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Bạn không có quyền xem thông tin đăng ký này");
        }

        VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(registration);
        attachQrCode(dto, registration.getAccessCode());
        return dto;
    }

    @PreAuthorize("hasAnyRole('ADMIN','SECURITY')")
    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getAll() {
        return visitorRegistrationRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(reg -> {
                    VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(reg);
                    attachQrCode(dto, reg.getAccessCode());
                    return dto;
                })
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN')")
    @Transactional
    @Override
    public VisitorRegistrationDTO cancel(Long id) {
        VisitorRegistration registration = visitorRegistrationRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy thông tin đăng ký khách"));

        Users currentUser = userService.getCurrentUser();
        String roleName = currentUser.getRole() != null ? currentUser.getRole().getName() : "";

        if ("RESIDENT".equalsIgnoreCase(roleName)
                && registration.getRegisteredBy() != null
                && !registration.getRegisteredBy().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Bạn không có quyền hủy đăng ký này");
        }

        if (!isWaitingStatus(registration.getStatus())) {
            throw new BadRequestException("Chỉ có đăng ký ở trạng thái CHỜ ĐẾN mới được hủy");
        }

        registration.setStatus(VisitorStatus.CANCELLED);
        VisitorRegistration updated = visitorRegistrationRepository.save(registration);
        return visitorRegistrationMapper.toDto(updated);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getToday() {
        return visitorRegistrationRepository
                .findByVisitDateOrderByExpectedCheckInAsc(LocalDate.now())
                .stream()
                .map(reg -> {
                    VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(reg);
                    attachQrCode(dto, reg.getAccessCode());
                    return dto;
                })
                .toList();
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional(readOnly = true)
    @Override
    public List<VisitorRegistrationDTO> getByStatus(String status) {
        try {
            VisitorStatus visitorStatus = VisitorStatus.valueOf(status.toUpperCase());
            return visitorRegistrationRepository
                    .findByStatusOrderByCreatedAtDesc(visitorStatus)
                    .stream()
                    .map(reg -> {
                        VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(reg);
                        attachQrCode(dto, reg.getAccessCode());
                        return dto;
                    })
                    .toList();
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Trạng thái không hợp lệ: " + status);
        }
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional
    @Override
    public VisitorRegistrationDTO checkIn(Long id) {
        VisitorRegistration registration = visitorRegistrationRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy thông tin đăng ký khách"));
        return doCheckIn(registration);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional
    @Override
    public VisitorRegistrationDTO checkInByAccessCode(String accessCode) {
        String cleanCode = cleanAccessCode(accessCode);
        VisitorRegistration registration = visitorRegistrationRepository
                .findByAccessCodeIgnoreCase(cleanCode)
                .orElseThrow(() -> new BadRequestException("Mã truy cập không hợp lệ hoặc không tồn tại: " + cleanCode));
        return doCheckIn(registration);
    }

    private VisitorRegistrationDTO doCheckIn(VisitorRegistration registration) {
        if (registration.getStatus() == VisitorStatus.CHECKED_IN) {
            String checkInTime = registration.getActualCheckIn() != null
                    ? registration.getActualCheckIn().format(TIME_FORMATTER)
                    : "trước đó";
            throw new BadRequestException("Khách đã check-in vào lúc " + checkInTime);
        }
        if (registration.getStatus() == VisitorStatus.CHECKED_OUT) {
            throw new BadRequestException("Mã vé này đã hoàn tất check-out trước đó");
        }
        if (registration.getStatus() == VisitorStatus.CANCELLED) {
            throw new BadRequestException("Mã vé này đã bị hủy bởi cư dân");
        }
        if (!isWaitingStatus(registration.getStatus())) {
            throw new BadRequestException("Vé không ở trạng thái hợp lệ để vào cửa (Trạng thái: " + registration.getStatus() + ")");
        }

        registration.setStatus(VisitorStatus.CHECKED_IN);
        registration.setActualCheckIn(LocalDateTime.now());
        VisitorRegistration saved = visitorRegistrationRepository.save(registration);

        // Gửi thông báo tự động tới cư dân
        sendVisitorNotification(
                saved,
                "Khách đã tới tòa nhà",
                "Khách " + (saved.getVisitor() != null ? saved.getVisitor().getFullName() : "") +
                        " vừa làm thủ tục check-in vào tòa nhà lúc " + saved.getActualCheckIn().format(TIME_FORMATTER) + "."
        );

        VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(saved);
        attachQrCode(dto, saved.getAccessCode());
        return dto;
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional
    @Override
    public VisitorRegistrationDTO checkOut(Long id) {
        VisitorRegistration registration = visitorRegistrationRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy thông tin đăng ký khách"));
        return doCheckOut(registration);
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional
    @Override
    public VisitorRegistrationDTO checkOutByAccessCode(String accessCode) {
        String cleanCode = cleanAccessCode(accessCode);
        VisitorRegistration registration = visitorRegistrationRepository
                .findByAccessCodeIgnoreCase(cleanCode)
                .orElseThrow(() -> new BadRequestException("Mã truy cập không hợp lệ hoặc không tồn tại: " + cleanCode));
        return doCheckOut(registration);
    }

    private VisitorRegistrationDTO doCheckOut(VisitorRegistration registration) {
        if (registration.getStatus() != VisitorStatus.CHECKED_IN) {
            throw new BadRequestException("Chỉ khách đang ở trong tòa nhà (CHECKED_IN) mới có thể làm thủ tục rời đi");
        }

        registration.setStatus(VisitorStatus.CHECKED_OUT);
        registration.setActualCheckOut(LocalDateTime.now());
        VisitorRegistration saved = visitorRegistrationRepository.save(registration);

        // Gửi thông báo tới cư dân
        sendVisitorNotification(
                saved,
                "Khách đã rời tòa nhà",
                "Khách " + (saved.getVisitor() != null ? saved.getVisitor().getFullName() : "") +
                        " đã check-out rời khỏi tòa nhà lúc " + saved.getActualCheckOut().format(TIME_FORMATTER) + "."
        );

        VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(saved);
        attachQrCode(dto, saved.getAccessCode());
        return dto;
    }

    @PreAuthorize("hasAnyRole('RESIDENT','ADMIN','SECURITY')")
    @Transactional(readOnly = true)
    @Override
    public VisitorRegistrationDTO getByAccessCode(String accessCode) {
        String cleanCode = cleanAccessCode(accessCode);
        VisitorRegistration registration = visitorRegistrationRepository
                .findByAccessCodeIgnoreCase(cleanCode)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy vé ra vào với mã: " + cleanCode));

        VisitorRegistrationDTO dto = visitorRegistrationMapper.toDto(registration);
        attachQrCode(dto, registration.getAccessCode());
        return dto;
    }

    @Override
    public String getQrCode(Long id) {
        VisitorRegistration registration = visitorRegistrationRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Không tìm thấy thông tin đăng ký khách"));
        return QRCode.generateQrCode(registration.getAccessCode(), 300, 300);
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Transactional(readOnly = true)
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

    private void attachQrCode(VisitorRegistrationDTO dto, String accessCode) {
        if (accessCode != null && !accessCode.isBlank()) {
            try {
                dto.setQrCodeBase64(QRCode.generateQrCode(accessCode, 300, 300));
            } catch (Exception ignored) {
            }
        }
    }

    private void sendVisitorNotification(VisitorRegistration registration, String title, String content) {
        try {
            if (registration.getRegisteredBy() != null) {
                notificationService.sendToUser(
                        registration.getRegisteredBy().getId(),
                        title,
                        content,
                        NotificationType.VISITOR
                );
            }
        } catch (Exception ignored) {
            // Log & continue without breaking main transaction
        }
    }

    private boolean isWaitingStatus(VisitorStatus status) {
        return status == VisitorStatus.REGISTERED
                || status == VisitorStatus.APPROVED
                || status == VisitorStatus.PENDING;
    }

    private String cleanAccessCode(String raw) {
        if (raw == null) return "";
        String trimmed = raw.trim();
        // Remove common URL prefix or QR format prefixes if scanned via barcode reader
        if (trimmed.startsWith("ACCESS:")) {
            trimmed = trimmed.substring(7).trim();
        }
        return trimmed;
    }

    private String generateAccessCode() {
        return "VP-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();
    }
}
