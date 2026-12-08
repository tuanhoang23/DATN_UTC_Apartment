package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.ResidentStatus;
import com.utc.smartapartment.Enum.UserStatus;
import com.utc.smartapartment.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {
    List<Users> findAllByStatus(UserStatus status);
    
    Optional<Users> findByUsername(String username);

    boolean existsByUsername(String username);

    @Query("""
        SELECT DISTINCT u
        FROM Users u
        JOIN Resident r ON r.user.id = u.id
        JOIN Apartment a ON r.apartment.id = a.id
        WHERE a.floor.id = :floorId
          AND r.status = :status
          AND (u.role.name = 'ROLE_RESIDENT' OR u.role.name = 'RESIDENT' OR (u.role.name != 'ROLE_ADMIN' AND u.role.name != 'ADMIN'))
    """)
    List<Users> findUsersByFloor(@Param("floorId") Long floorId, @Param("status") ResidentStatus status);

    @Query("""
        SELECT DISTINCT u
        FROM Users u
        JOIN Resident r ON r.user.id = u.id
        JOIN Apartment a ON r.apartment.id = a.id
        JOIN Floor f ON a.floor.id = f.id
        WHERE f.building.id = :buildingId
          AND r.status = :status
          AND (u.role.name = 'ROLE_RESIDENT' OR u.role.name = 'RESIDENT' OR (u.role.name != 'ROLE_ADMIN' AND u.role.name != 'ADMIN'))
    """)
    List<Users> findUsersByBuilding(@Param("buildingId") Long buildingId, @Param("status") ResidentStatus status);

    @Query("""
        SELECT u FROM Users u
        WHERE (u.role.name = 'ROLE_ADMIN' OR u.role.name = 'ADMIN')
          AND u.status = :status
    """)
    List<Users> findAdmins(@Param("status") UserStatus status);

    @Query("""
        SELECT DISTINCT u
        FROM Users u
        JOIN Resident r ON r.user.id = u.id
        JOIN Apartment a ON r.apartment.id = a.id
        JOIN Floor f ON a.floor.id = f.id
        WHERE f.building.id IN :buildingIds
          AND r.status = :status
          AND (u.role.name = 'ROLE_RESIDENT' OR u.role.name = 'RESIDENT' OR (u.role.name != 'ROLE_ADMIN' AND u.role.name != 'ADMIN'))
    """)
    List<Users> findUsersByBuildings(@Param("buildingIds") List<Long> buildingIds, @Param("status") ResidentStatus status);

    @Query("""
        SELECT DISTINCT u
        FROM Users u
        WHERE u.status = :status
          AND (u.role.name = 'ROLE_RESIDENT' OR u.role.name = 'RESIDENT' OR u.id IN (SELECT r.user.id FROM Resident r WHERE r.user.id IS NOT NULL AND r.status = :residentStatus))
          AND (u.role.name != 'ROLE_ADMIN' AND u.role.name != 'ADMIN')
    """)
    List<Users> findAllResidents(@Param("status") UserStatus status, @Param("residentStatus") ResidentStatus residentStatus);
}