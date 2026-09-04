package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.NotificationUser;
import java.util.List;
import java.util.Optional;

public interface iNotificationUserService {
    List<NotificationUser> findAll();
    Optional<NotificationUser> findById(Long id);
    List<NotificationUser> findByNotificationId(Long notificationId);
    List<NotificationUser> findByUserId(Long userId);
    NotificationUser save(NotificationUser nu);
    void deleteById(Long id);
}