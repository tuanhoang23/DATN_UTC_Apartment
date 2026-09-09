package com.utc.smartapartment.dto.request;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeOwnerDTO {

    Long apartmentId;

    Long newResidentId;

    LocalDate changeDate;
}
