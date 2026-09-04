package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.NotificationUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationUserRepository extends JpaRepository<NotificationUser, Long> {
    // Additional query methods can be added as needed
}