package com.utc.smartapartment.repository;

import com.utc.smartapartment.Enum.VisitorStatus;
import com.utc.smartapartment.entity.Visitor;
import com.utc.smartapartment.entity.VisitorRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface VisitorRegistrationRepository extends JpaRepository<VisitorRegistration, Long> {
    List<VisitorRegistration> findByVisitorId(Long visitorId);

    List<VisitorRegistration> findByApartmentId(Long apartmentId);

    List<VisitorRegistration> findByRegisteredBy(Long userId);

    List<VisitorRegistration> findByRegisteredByIdOrderByCreatedAtDesc(Long userId);

    List<VisitorRegistration> findAllByOrderByCreatedAtDesc();

    List<VisitorRegistration> findByStatusOrderByCreatedAtDesc(VisitorStatus status);

    List<VisitorRegistration> findByVisitDateOrderByExpectedCheckInAsc(LocalDate visitDate);

    Optional<VisitorRegistration> findByAccessCode(String accessCode);

    Optional<VisitorRegistration> findByAccessCodeIgnoreCase(String accessCode);

    @Query("""
        SELECT DISTINCT vr.visitor
        FROM VisitorRegistration vr
        WHERE vr.apartment.id = :apartmentId
        ORDER BY vr.visitor.fullName
    """)
    List<Visitor> findVisitorsByApartmentId(
            Long apartmentId
    );
}
