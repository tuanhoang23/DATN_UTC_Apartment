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
    """)
    List<Users> findUsersByBuilding(@Param("buildingId") Long buildingId, @Param("status") ResidentStatus status);
}