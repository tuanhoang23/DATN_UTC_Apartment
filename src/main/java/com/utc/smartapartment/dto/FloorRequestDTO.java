package com.utc.smartapartment.dto;


import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FloorRequestDTO {

    private Long buildingId;

    private List<FloorDTO> floors;
}
