package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // Additional query methods can be added as needed
}