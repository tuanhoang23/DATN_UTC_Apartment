package com.utc.smartapartment.repository;

import com.utc.smartapartment.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
    // Additional query methods can be added as needed
}