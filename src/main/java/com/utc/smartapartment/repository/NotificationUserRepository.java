package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.NotificationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationUserRepository extends JpaRepository<NotificationUser, Long> {

    List<NotificationUser> findByUserIdOrderByNotificationCreatedAtDesc(Long userId);

    List<NotificationUser> findByUserIdAndIsReadFalseOrderByNotificationCreatedAtDesc(Long userId);

    Optional<NotificationUser> findByNotificationIdAndUserId(
            Long notificationId,
            Long userId
    );
    List<NotificationUser> findByUserIdAndIsReadFalse(Long userId);

    long countByUserIdAndIsReadFalse(Long userId);

    List<NotificationUser> findByUserId(Long id);
}