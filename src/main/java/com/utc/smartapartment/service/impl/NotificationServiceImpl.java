package com.utc.smartapartment.service.impl;

import com.utc.smartapartment.entity.Notification;
import com.utc.smartapartment.repository.NotificationRepository;
import com.utc.smartapartment.service.iNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements iNotificationService {
    private final NotificationRepository repository;

    @Override
    public List<Notification> findAll() {
        return repository.findAll();
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<Notification> findByCreatedBy(Long userId) {
        return repository.findAll().stream()
                .filter(n -> n.getCreatedBy() != null && n.getCreatedBy().getId().equals(userId))
                .toList();
    }

    @Override
    public Notification save(Notification notification) {
        return repository.save(notification);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
