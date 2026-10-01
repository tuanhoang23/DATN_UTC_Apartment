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

        List<Users> users =
                findTargetUsers(
                        dto.getTargetType(),
                        dto.getTargetId()
                );

        if (users.isEmpty()) {
            throw new BadRequestException(
                    "Không tìm thấy người nhận thông báo"
            );
        }

        Users currentUser =
                userService.getCurrentUser();

        Notification notification =
                new Notification();

        notification.setTitle(dto.getTitle());
        notification.setContent(dto.getContent());
        notification.setNotificationType(
                dto.getNotificationType()
        );
        notification.setTargetType(
                dto.getTargetType()
        );
        notification.setTargetId(
                dto.getTargetId()
        );


        notification.setCreatedBy(currentUser);

        notificationRepository.save(notification);


        AtomicInteger count = new AtomicInteger();
        List<NotificationUser> notificationUsers =
                users.stream()
                        .map(user -> {
                            count.getAndIncrement();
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

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public List<NotificationDTO> getMyNotifications() {

        Users currentUser = userService.getCurrentUser();

        List<NotificationUser> notificationUsers =
                notificationUserRepository
                        .findByUserId(currentUser.getId());

        return notificationUsers.stream()
                .map(notificationMapper::toDto)
                .toList();
    }

    @PreAuthorize("hasRole('RESIDENT')")
    @Override
    public long countUnread() {
        Users currentUser = userService.getCurrentUser();

        return notificationUserRepository
                .countByUserIdAndIsReadFalse(
                        currentUser.getId()
                );
    }

    @PreAuthorize("hasRole('RESIDENT')")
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

    @PreAuthorize("hasRole('RESIDENT')")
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

    @PreAuthorize("hasAnyRole('ADMIN', 'RESIDENT')")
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

    @PreAuthorize("hasRole('ADMIN')")
    @Override
    public void sendToUser(Long userId, String title, String content) {
        Users receiver = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Không tìm thấy user: " + userId
                        )
                );

        Users currentUser = userService.getCurrentUser();

        Notification notification = new Notification();

        notification.setTitle(title);
        notification.setContent(content);

        notification.setNotificationType(
                NotificationType.REPAIR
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
                .toList();
    }
    private List<Users> findUsersByFloor(Long floorId) {
        return  userRepository.findUsersByFloor(floorId,ResidentStatus.ACTIVE);
    }
    private List<Users> findUsersByBuilding(Long buildingId) {
        return  userRepository.findUsersByBuilding(buildingId,ResidentStatus.ACTIVE);
    }
    private List<Users> findAllUsers() {
        return userRepository.findAllByStatus(UserStatus.ACTIVE);
    }


}
