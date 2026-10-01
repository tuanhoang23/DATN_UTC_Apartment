package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.MaintenancePriority;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import com.utc.smartapartment.entity.MaintenanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {
    List<MaintenanceRequest> findByCreatedById(Long userId);
    Optional<MaintenanceRequest> findByIdAndCreatedById(Long id, Long userId);
    List<MaintenanceRequest> findByStatus(MaintenanceStatus status);

    @Query("""
        SELECT m
        FROM MaintenanceRequest m
        ORDER BY m.priority ASC
    """)
    List<MaintenanceRequest> fillterByPriority(MaintenancePriority priority);


}