package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.Enum.*;
import com.utc.smartapartment.dto.request.CreateNotificationDTO;
import com.utc.smartapartment.entity.Notification;
import com.utc.smartapartment.entity.NotificationUser;
import com.utc.smartapartment.entity.Resident;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.exception.BadRequestException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.repository.NotificationRepository;
import com.utc.smartapartment.repository.NotificationUserRepository;
import com.utc.smartapartment.repository.ResidentRepository;
import com.utc.smartapartment.repository.UserRepository;
import com.utc.smartapartment.service.iNotificationService;
import com.utc.smartapartment.service.iUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Override
    public List<Notification> findAll() {
        return notificationRepository.findAll();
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

    @Override
    public void sendToUser(Long userId, String title, String content, NotificationType type, TagetNotificationType targetType, Long targetId) {

        Users user = userRepository.findById(userId) .orElseThrow(() ->
                new BadRequestException(
                        "Không tìm thấy user"
                )
        );

        Notification notification = new Notification();
        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotificationType(type);
        notification.setTargetType(targetType);
        notification.setTargetId(targetId);

        notificationRepository.save(notification);

        NotificationUser notificationUser =
                new NotificationUser();

        notificationUser.setNotification(notification);
        notificationUser.setUser(user);
        notificationUser.setIsRead(false);

        notificationUserRepository.save(notificationUser);


    }

    @Override
    public void sendToApartment(Long apartmentId, String title, String content, NotificationType type) {

        List<Resident> residents =
                residentRepository.findByApartmentIdAndStatus(
                        apartmentId,
                        ResidentStatus.ACTIVE
                );

        if (residents.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Căn hộ không có cư dân"
            );
        }
        Notification notification = new Notification();

        notification.setTitle(title);
        notification.setContent(content);
        notification.setNotificationType(type);
        notification.setTargetType(TagetNotificationType.APARTMENT);
        notification.setTargetId(apartmentId);

        notificationRepository.save(notification);

        for (Resident resident : residents) {

            Users user = resident.getUser();

            NotificationUser notificationUser =
                    new NotificationUser();

            notificationUser.setNotification(notification);
            notificationUser.setUser(user);
            notificationUser.setIsRead(false);

            notificationUserRepository.save(
                    notificationUser
            );
        }
    }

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
