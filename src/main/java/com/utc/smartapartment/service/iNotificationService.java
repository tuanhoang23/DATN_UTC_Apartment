package com.utc.smartapartment.service;

import com.utc.smartapartment.Enum.NotificationType;
import com.utc.smartapartment.Enum.TagetNotificationType;
import com.utc.smartapartment.dto.NotificationDTO;
import com.utc.smartapartment.dto.request.CreateNotificationDTO;
import com.utc.smartapartment.entity.Notification;
import java.util.List;
import java.util.Optional;


public interface iNotificationService {
    List<Notification> findAll();
    Optional<Notification> findById(Long id);
    List<Notification> findByCreatedBy(Long userId);
    Notification save(Notification notification);
    void deleteById(Long id);
    void sendToUser(Long userId, String title, String content, NotificationType type, TagetNotificationType targetType, Long targetId);
    void sendToApartment(Long apartmentId, String title, String content, NotificationType type);
    void createNotification(CreateNotificationDTO dto);


}