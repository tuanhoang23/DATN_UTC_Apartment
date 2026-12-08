package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class VisitorRegistrationDTO {
    private Long id;
    private Long visitorId;
    private Long apartmentId;
    private Long registeredBy;
    private LocalDate visitDate;
    private LocalDateTime expectedCheckIn;
    private LocalDateTime expectedCheckOut;
    private LocalDateTime actualCheckIn;
    private LocalDateTime actualCheckOut;
    private String accessCode;
    private String status;
    private String note;
    private LocalDateTime createdAt;

    // Chi tiết bổ sung cho hiển thị & QR Code
    private String visitorName;
    private String visitorPhone;
    private String visitorCitizenId;
    private String apartmentCode;
    private String buildingName;
    private String registeredByName;
    private String qrCodeBase64;
}
