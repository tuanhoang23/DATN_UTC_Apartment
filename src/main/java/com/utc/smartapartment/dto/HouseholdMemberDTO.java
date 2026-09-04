package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class HouseholdMemberDTO {
    private Long id;
    private Long householdId;
    private Long residentId;
    private String relationship;
    private Boolean isHead;
    private LocalDateTime createdAt;
}
