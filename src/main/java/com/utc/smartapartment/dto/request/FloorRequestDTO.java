package com.utc.smartapartment.dto.request;


import com.utc.smartapartment.dto.FloorDTO;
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
