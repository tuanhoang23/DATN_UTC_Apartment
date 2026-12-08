package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.NotificationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationUserRepository extends JpaRepository<NotificationUser, Long> {

    @Query("""
        SELECT nu FROM NotificationUser nu
        JOIN FETCH nu.notification n
        WHERE nu.user.id = :userId
        ORDER BY n.createdAt DESC, nu.id DESC
    """)
    List<NotificationUser> findByUserIdOrderByNotificationCreatedAtDesc(@Param("userId") Long userId);

    @Query("""
        SELECT nu FROM NotificationUser nu
        JOIN FETCH nu.notification n
        WHERE nu.user.id = :userId AND nu.isRead = false
        ORDER BY n.createdAt DESC, nu.id DESC
    """)
    List<NotificationUser> findByUserIdAndIsReadFalseOrderByNotificationCreatedAtDesc(@Param("userId") Long userId);

    Optional<NotificationUser> findByNotificationIdAndUserId(
            Long notificationId,
            Long userId
    );
    List<NotificationUser> findByUserIdAndIsReadFalse(Long userId);

    long countByUserIdAndIsReadFalse(Long userId);

    List<NotificationUser> findByUserId(Long id);
}