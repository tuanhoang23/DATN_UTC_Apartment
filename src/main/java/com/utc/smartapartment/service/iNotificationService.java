package com.utc.smartapartment.service;

import com.utc.smartapartment.entity.Notification;
import java.util.List;
import java.util.Optional;

public interface iNotificationService {
    List<Notification> findAll();
    Optional<Notification> findById(Long id);
    List<Notification> findByCreatedBy(Long userId);
    Notification save(Notification notification);
    void deleteById(Long id);
}