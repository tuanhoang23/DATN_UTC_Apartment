package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    Optional<Visitor> findByCitizenId(String citizenId);

    boolean existsByCitizenId(String citizenId);

    Optional<Visitor> findByPhone(String phone);

}