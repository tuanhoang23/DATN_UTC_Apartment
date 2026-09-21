package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.NotificationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationUserRepository extends JpaRepository<NotificationUser, Long> {

    List<NotificationUser> findByUserIdOrderByNotificationCreatedAtDesc(Long userId);

    List<NotificationUser> findByUserIdAndIsReadFalseOrderByNotificationCreatedAtDesc(Long userId);

    long countByUserIdAndIsReadFalse(Long userId);
}