package com.utc.smartapartment.dto;

import lombok.*;
import lombok.experimental.FieldDefaults;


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
     Long roleId;
     String status = "ACTIVE";
}
