package com.utc.smartapartment.dto.respone;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse {

    private int status;
    private String message;
}
