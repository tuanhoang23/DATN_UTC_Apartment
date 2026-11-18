package com.utc.smartapartment.dto;

import com.utc.smartapartment.Enum.ResidentStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
public class ResidentDTO {
    private Long id;
    private Long userId;
    private Long apartmentId;
    private String citizenId;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String phone;
    private String email;
    private String apartmentCode;
    private LocalDate moveInDate;
    private LocalDate moveOutDate;
    private ResidentStatus status;
    private LocalDateTime createdAt;
    private String residenceType;
    private Boolean isHead;
    private String relationship;

}
