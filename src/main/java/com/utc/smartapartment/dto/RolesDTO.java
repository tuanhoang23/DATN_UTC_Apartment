package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO cho bảng `roles`.
 */
@Getter
@Setter
@NoArgsConstructor
public class RolesDTO {
    private Long id;
    private String name;
    private String description;
}
