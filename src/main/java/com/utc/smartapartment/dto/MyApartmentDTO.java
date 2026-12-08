package com.utc.smartapartment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MyApartmentDTO {
    Long apartmentId;
    String apartmentCode;
    String buildingName;
    Integer floorNumber;
    BigDecimal area;
    Integer numberOfRooms;
    String status;           // OWNER_OCCUPIED, RENTED, VACANT
    String description;
    String ownershipStatus;  // ACTIVE (chính chủ) | MEMBER (thành viên) | TENANT (người thuê) | RESIDING
    String relationship;     // Quan hệ hộ khẩu (Chủ hộ, Vợ, Con...)
    LocalDate startDate;
    String roleType;         // RESIDING (Căn đang ở) hoặc RENTED_OUT (Căn cho thuê)
    boolean isOwner;         // true nếu cư dân hiện tại là chủ sở hữu căn hộ
    boolean isLivingHere;    // true nếu là căn đang ở
    boolean canManage;       // true nếu được can thiệp vào căn hộ

    @JsonProperty("isOwner")
    public boolean isOwner() {
        return this.isOwner;
    }

    @JsonProperty("isOwner")
    public void setIsOwner(boolean isOwner) {
        this.isOwner = isOwner;
    }

    @JsonProperty("isLivingHere")
    public boolean isLivingHere() {
        return this.isLivingHere;
    }

    @JsonProperty("isLivingHere")
    public void setIsLivingHere(boolean isLivingHere) {
        this.isLivingHere = isLivingHere;
    }

    @JsonProperty("livingHere")
    public boolean getLivingHere() {
        return this.isLivingHere;
    }
}
