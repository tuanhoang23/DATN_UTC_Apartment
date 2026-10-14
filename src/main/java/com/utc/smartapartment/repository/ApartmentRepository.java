package com.utc.smartapartment.repository;

import com.utc.smartapartment.dto.ApartmentDTO;
import com.utc.smartapartment.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, Long> {
    Optional<Apartment> findByApartmentCode(String apartmentCode);

    boolean existsByApartmentCode(String apartmentCode);

    @Query(value = """
    SELECT
        a.floor_id,
       f.floor_number,
       b.name,
       a.apartment_code,
       a.area,
       a.number_of_rooms,
       a.status,
       a.description,
       a.created_at,
       a.id
    FROM apartments a
    JOIN floors f ON a.floor_id = f.id
    JOIN buildings b ON f.building_id = b.id
    """, nativeQuery = true)
    List<ApartmentDTO> findAllCustomApartmentInfo();


    @Query(value = """
    SELECT
        a.floor_id,
       f.floor_number,
       b.name,
       a.apartment_code,
       a.area,
       a.number_of_rooms,
       a.status,
       a.description,
       a.created_at,
       a.id
    FROM apartments a
    JOIN floors f ON a.floor_id = f.id
    JOIN buildings b ON f.building_id = b.id
    WHERE a.id = :id
    """, nativeQuery = true)
    ApartmentDTO findOneCustomApartmentInfo(@Param("id") Long id);





    List<Apartment> findByFloorId(Long floorId);

    List<Apartment> findByStatus(String status);
}
