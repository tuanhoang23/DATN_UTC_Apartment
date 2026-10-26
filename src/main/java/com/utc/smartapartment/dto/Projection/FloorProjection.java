package com.utc.smartapartment.dto.Projection;

public interface FloorProjection {
    Long getBuildingId();

    String getBuildingCode();

    Long getFloorId();

    Integer getFloorNumber();

    String getDescription();

    Long getTotalApartments();
}
