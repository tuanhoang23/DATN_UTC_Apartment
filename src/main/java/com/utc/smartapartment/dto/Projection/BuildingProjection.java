package com.utc.smartapartment.dto.Projection;

import java.time.LocalDateTime;

public interface BuildingProjection {
    Long getId();

    String getBuildingCode();

    String getName();

    String getAddress();

    Integer getNumberOfFloors();

    String getDescription();

    LocalDateTime getCreatedAt();

    Long getTotalApartments();
}
