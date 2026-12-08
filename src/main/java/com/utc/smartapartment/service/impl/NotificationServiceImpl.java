package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.*;
import com.utc.smartapartment.dto.NotificationDTO;
import com.utc.smartapartment.dto.request.CreateNotificationDTO;
import com.utc.smartapartment.entity.Notification;
import com.utc.smartapartment.entity.NotificationUser;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.mapper.NotificationMapper;
import com.utc.smartapartment.repository.NotificationRepository;
import com.utc.smartapartment.repository.NotificationUserRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.repository.UserRepository;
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
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class NotificationServiceImpl implements iNotificationService {
    NotificationRepository notificationRepository;
    NotificationUserRepository notificationUserRepository;
    UserRepository userRepository;
    iUserService userService;
    ResidentRepository residentRepository;
    NotificationMapper notificationMapper;

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public List<NotificationDTO> findAll() {
        List<Notification> notifications = notificationRepository.findAll();
        return notifications.stream().map(notificationMapper::toDto).toList();
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return notificationRepository.findById(id);
    }

    @Override
    public List<Notification> findByCreatedBy(Long userId) {
        return notificationRepository.findAll().stream()
                .filter(n -> n.getCreatedBy() != null && n.getCreatedBy().getId().equals(userId))
                .toList();
    }

    @Override
    public Notification save(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Override
    public void deleteById(Long id) {
        notificationRepository.deleteById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Override
    public void createNotification(CreateNotificationDTO dto) {
        List<Users> users;
        if (dto.getTargetIds() != null && !dto.getTargetIds().isEmpty()) {
            if (dto.getTargetType() == TagetNotificationType.BUILDING) {
                users = userRepository.findUsersByBuildings(dto.getTargetIds(), ResidentStatus.ACTIVE);
            } else {
                users = findTargetUsers(dto.getTargetType(), dto.getTargetId());
            }
        } else {
            users = findTargetUsers(dto.getTargetType(), dto.getTargetId());
        }

        Users currentUser = null;
        try {
            currentUser = userService.getCurrentUser();
        } catch (Exception ignored) {}

        final Long currentUserId = currentUser != null ? currentUser.getId() : null;

        // Chỉ phát thông báo cho CƯ DÂN, loại bỏ ADMIN và chính tài khoản admin đang phát tin
        List<Users> residentUsers = (users != null ? users : List.<Users>of()).stream()
                .filter(Objects::nonNull)
                .filter(u -> {
                    if (currentUserId != null && currentUserId.equals(u.getId())) {
                        return false;
                    }
                    if (u.getRole() != null) {
                        String roleName = u.getRole().getName();
                        if ("ROLE_ADMIN".equalsIgnoreCase(roleName) || "ADMIN".equalsIgnoreCase(roleName)) {
                            return false;
                        }
                    }
                    return true;
                })
                .distinct()
                .toList();

        if (residentUsers.isEmpty()) {
            throw new BadRequestException(
                    "Không tìm thấy cư dân nào nhận thông báo trong phạm vi đã chọn"
            );
        }

        Notification notification =
                new Notification();

        notification.setTitle(dto.getTitle());
        notification.setContent(dto.getContent());
        notification.setNotificationType(
                dto.getNotificationType() != null ? dto.getNotificationType() : NotificationType.SYSTEM
        );
        notification.setTargetType(
                dto.getTargetType()
        );
        notification.setTargetId(
                dto.getTargetId()
        );


        notification.setCreatedBy(currentUser);
        notification.setCreatedAt(LocalDateTime.now());

        notificationRepository.save(notification);


        List<NotificationUser> notificationUsers =
                residentUsers.stream()
                        .map(user -> {
                            NotificationUser notificationUser =
                                    new NotificationUser();

                            notificationUser.setNotification(
                                    notification
                            );

                            notificationUser.setUser(user);

                            notificationUser.setIsRead(false);

                            return notificationUser;
                        })
                        .toList();


        notificationUserRepository.saveAll(
                notificationUsers
        );


    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    public List<NotificationDTO> getMyNotifications() {

        Users currentUser = userService.getCurrentUser();

        List<NotificationUser> notificationUsers =
                notificationUserRepository
                        .findByUserIdOrderByNotificationCreatedAtDesc(currentUser.getId());

        return notificationUsers.stream()
                .map(notificationMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    public long countUnread() {
        Users currentUser = userService.getCurrentUser();

        return notificationUserRepository
                .countByUserIdAndIsReadFalse(
                        currentUser.getId()
                );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    public NotificationDTO markAsRead(Long notificationId) {
        Users currentUser = userService.getCurrentUser();

        NotificationUser notificationUser =
                notificationUserRepository
                        .findByNotificationIdAndUserId(
                                notificationId,
                                currentUser.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy thông báo"
                                )
                        );

        if (!Boolean.TRUE.equals(notificationUser.getIsRead())) {
            notificationUser.setIsRead(true);
            notificationUser.setReadAt(LocalDateTime.now());

            notificationUserRepository.save(notificationUser);
        }
        return notificationMapper.toDto(notificationUser);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    public void readAll() {
        Users currentUser = userService.getCurrentUser();

        List<NotificationUser> notifications =
                notificationUserRepository
                        .findByUserIdAndIsReadFalse(
                                currentUser.getId()
                        );

        notifications.forEach(item -> {
            item.setIsRead(true);
            item.setReadAt(LocalDateTime.now());
        });

        notificationUserRepository.saveAll(notifications);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT', 'SECURITY')")
    @Override
    public NotificationDTO getNotificationDetail(Long notificationId) {

        Users currentUser = userService.getCurrentUser();

        NotificationUser notificationUser =
                notificationUserRepository
                        .findByNotificationIdAndUserId(
                                notificationId,
                                currentUser.getId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Không tìm thấy thông báo hoặc bạn không có quyền xem thông báo này"
                                )
                        );

        return notificationMapper.toDto(notificationUser);
    }

    @Override
    @Transactional
    public void sendToUser(Long userId, String title, String content, NotificationType type) {
        Users receiver = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy user: " + userId
                        )
                );

        Users currentUser = null;
        try {
            currentUser = userService.getCurrentUser();
        } catch (Exception ignored) {}

        Notification notification = new Notification();

        notification.setTitle(title);
        notification.setContent(content);

        notification.setNotificationType(
                type != null ? type : NotificationType.SYSTEM
        );

        notification.setTargetType(
                TagetNotificationType.USER
        );

        notification.setTargetId(userId);
        notification.setCreatedBy(currentUser);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification =
                notificationRepository.save(notification);


        NotificationUser notificationUser =
                new NotificationUser();

        notificationUser.setNotification(savedNotification);
        notificationUser.setUser(receiver);
        notificationUser.setIsRead(false);

        notificationUserRepository.save(notificationUser);
    }

    @Override
    @Transactional
    public void sendToUser(Long userId, String title, String content) {
        sendToUser(userId, title, content, NotificationType.REPAIR);
    }

    @Override
    @Transactional
    public void sendToAdmins(String title, String content, NotificationType type) {
        List<Users> admins = userRepository.findAdmins(UserStatus.ACTIVE);
        if (admins == null || admins.isEmpty()) {
            return;
        }

        Users currentUser = null;
        try {
            currentUser = userService.getCurrentUser();
        } catch (Exception ignored) {}

        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotificationType(type != null ? type : NotificationType.SYSTEM);
        notification.setTargetType(TagetNotificationType.USER);
        notification.setCreatedBy(currentUser);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);

        List<NotificationUser> list = admins.stream().map(admin -> {
            NotificationUser nu = new NotificationUser();
            nu.setNotification(savedNotification);
            nu.setUser(admin);
            nu.setIsRead(false);
            return nu;
        }).toList();

        notificationUserRepository.saveAll(list);
    }

    @Override
    @Transactional
    public void sendToApartment(Long apartmentId, String title, String content, NotificationType type) {
        List<Users> receivers = findUsersByApartment(apartmentId);
        if (receivers == null || receivers.isEmpty()) {
            return;
        }

        Users currentUser = null;
        try {
            currentUser = userService.getCurrentUser();
        } catch (Exception ignored) {}

        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotificationType(type != null ? type : NotificationType.INVOICE);
        notification.setTargetType(TagetNotificationType.APARTMENT);
        notification.setTargetId(apartmentId);
        notification.setCreatedBy(currentUser);
        notification.setCreatedAt(LocalDateTime.now());

        Notification savedNotification = notificationRepository.save(notification);

        List<NotificationUser> list = receivers.stream().map(u -> {
            NotificationUser nu = new NotificationUser();
            nu.setNotification(savedNotification);
            nu.setUser(u);
            nu.setIsRead(false);
            return nu;
        }).toList();

        notificationUserRepository.saveAll(list);
    }

    private List<Users> findTargetUsers( TagetNotificationType targetType, Long targetId){

        switch (targetType) {

            case TagetNotificationType.USER:
                return findUser(targetId);

            case TagetNotificationType.APARTMENT:
                return findUsersByApartment(targetId);

            case TagetNotificationType.FLOOR:
                return findUsersByFloor(targetId);

            case TagetNotificationType.BUILDING:
                return findUsersByBuilding(targetId);

            case TagetNotificationType.SYSTEM:
                return findAllUsers();

            default:
                throw new BadRequestException(
                        "Nơi gửi không hợp lệ"
                );
        }
    }
    private List<Users> findUser(Long userId) {
        Users user = userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Không tìm thấy user"
                        )
                );

        return List.of(user);
    }
    private List<Users> findUsersByApartment(Long apartmentId) {
        List<Resident> residents =
                residentRepository
                        .findByApartmentIdAndStatus(
                                apartmentId,
                                ResidentStatus.ACTIVE
                        );

        return residents.stream()
                .map(Resident::getUser)
                .filter(Objects::nonNull)
                .filter(u -> u.getRole() == null || (!"ROLE_ADMIN".equalsIgnoreCase(u.getRole().getName()) && !"ADMIN".equalsIgnoreCase(u.getRole().getName())))
                .toList();
    }
    private List<Users> findUsersByFloor(Long floorId) {
        return  userRepository.findUsersByFloor(floorId,ResidentStatus.ACTIVE);
    }
    private List<Users> findUsersByBuilding(Long buildingId) {
        return  userRepository.findUsersByBuilding(buildingId,ResidentStatus.ACTIVE);
    }
    private List<Users> findAllUsers() {
        return userRepository.findAllResidents(UserStatus.ACTIVE, ResidentStatus.ACTIVE);
    }


}
