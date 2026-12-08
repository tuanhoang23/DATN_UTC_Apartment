package com.utc.smartapartment.dto.Projection;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface ApartmentProjection {
    Long getFloorId();

    Integer getFloorNumber();

    String getBuildingName();

    String getApartmentCode();

    BigDecimal getArea();

    Integer getNumberOfRooms();

    String getStatus();

    String getDescription();

    LocalDateTime getCreatedAt();

    Long getId();

    String getOwnerName();

    String getOwnerPhone();

    Integer getMemberCount();
}
