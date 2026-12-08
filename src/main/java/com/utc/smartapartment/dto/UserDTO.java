package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserDTO {

     Long id;
     String username;
     String password;
     String email;
     String phone;
     String fullName;
     LocalDateTime createdAt;
     Long roleId;
     String roleName;
     String status = "ACTIVE";
}
