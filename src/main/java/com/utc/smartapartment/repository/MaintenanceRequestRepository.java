package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.MaintenancePriority;
import com.utc.smartapartment.Enum.MaintenanceStatus;
import com.utc.smartapartment.entity.MaintenanceRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    @EntityGraph(attributePaths = {"apartment", "apartment.floor", "apartment.floor.building", "createdBy"})
    @Query("SELECT m FROM MaintenanceRequest m ORDER BY m.createdAt DESC, m.id DESC")
    List<MaintenanceRequest> findAll();

    @EntityGraph(attributePaths = {"apartment", "apartment.floor", "apartment.floor.building", "createdBy"})
    @Query("SELECT m FROM MaintenanceRequest m WHERE m.createdBy.id = :userId ORDER BY m.createdAt DESC, m.id DESC")
    List<MaintenanceRequest> findByCreatedById(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"apartment", "apartment.floor", "apartment.floor.building", "createdBy"})
    Optional<MaintenanceRequest> findById(Long id);

    @EntityGraph(attributePaths = {"apartment", "apartment.floor", "apartment.floor.building", "createdBy"})
    Optional<MaintenanceRequest> findByIdAndCreatedById(Long id, Long userId);

    @EntityGraph(attributePaths = {"apartment", "apartment.floor", "apartment.floor.building", "createdBy"})
    @Query("SELECT m FROM MaintenanceRequest m WHERE m.status = :status ORDER BY m.createdAt DESC, m.id DESC")
    List<MaintenanceRequest> findByStatus(@Param("status") MaintenanceStatus status);

    @Query("""
        SELECT m
        FROM MaintenanceRequest m
        ORDER BY m.priority ASC
    """)
    List<MaintenanceRequest> fillterByPriority(MaintenancePriority priority);


}