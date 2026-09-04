package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class HouseholdDTO {
    private Long id;
    private Long apartmentId;
    private Long headResidentId;
    private Integer numberOfMembers;
    private String status;
    private LocalDateTime createdAt;
}
