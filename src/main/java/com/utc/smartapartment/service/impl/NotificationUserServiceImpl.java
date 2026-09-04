package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.NotificationUser;
import com.utc.smartapartment.repository.NotificationUserRepository;
import com.utc.smartapartment.service.iNotificationUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotificationUserServiceImpl implements iNotificationUserService {
    private final NotificationUserRepository repository;

    @Override
    public List<NotificationUser> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<NotificationUser> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<NotificationUser> findByNotificationId(Long notificationId) {
        return repository.findAll().stream()
                .filter(nu -> nu.getNotification() != null && nu.getNotification().getId().equals(notificationId))
                .toList();
    }

    @Override
    public List<NotificationUser> findByUserId(Long userId) {
        return repository.findAll().stream()
                .filter(nu -> nu.getUser() != null && nu.getUser().getId().equals(userId))
                .toList();
    }

    @Override
    public NotificationUser save(NotificationUser nu) {
        return repository.save(nu);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
