package com.utc.smartapartment.dto.Projection;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ResidentProjection {
    Long getId();

    Long getUserId();

    Long getApartmentId();

    String getApartmentCode();

    String getCitizenId();

    String getFullName();

    LocalDate getDateOfBirth();

    String getGender();

    String getPhone();

    String getEmail();

    LocalDate getMoveInDate();

    LocalDate getMoveOutDate();

    String getStatus();

    String getResidenceType();

    LocalDateTime getCreatedAt();

    Boolean getIsHead();

    String getRelationship();
}
