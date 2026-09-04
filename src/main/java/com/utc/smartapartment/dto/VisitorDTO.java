package com.utc.smartapartment.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * DTO cho bảng `visitors`.
 */
@Getter
@Setter
@NoArgsConstructor
public class VisitorDTO {
    private Long id;
    private String fullName;
    private String phone;
    private String citizenId;
    private LocalDateTime createdAt;
}
