package com.utc.smartapartment.controller;


import com.utc.smartapartment.ApiResponse.ApiResponse;
import com.utc.smartapartment.dto.ChangePasswordRequest;
import com.utc.smartapartment.dto.UserDTO;
import com.utc.smartapartment.entity.Users;
import com.utc.smartapartment.service.iUserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/user")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class UserController {
    iUserService userService;

    @PostMapping("/add")
    public UserDTO add(@RequestBody UserDTO user) throws BadRequestException {
        return userService.add(user);
    }

    @GetMapping("/get")
    public List<UserDTO> getAllUser() {
        return userService.findAll();
    }

    @GetMapping("/getOne/{id}")
    public UserDTO getOneUser(@PathVariable("id") long id) {
        return userService.findById(id);
    }

    @PutMapping("/update/{id}")
    public UserDTO updateUser(@PathVariable("id") Long id , @RequestBody UserDTO user){
        return userService.update(id,user);
    }
    @GetMapping("/me")
    public ResponseEntity<String> getCurrentUser(
            Authentication authentication
    ) {
        String username = authentication.getName();

        return ResponseEntity.ok(username);
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserDTO>> getMyProfile() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        "Lấy thông tin hồ sơ tài khoản thành công",
                        userService.getMyProfile()
                )
        );
    }


    @PutMapping("/update/pwd/")
    public ResponseEntity<String> updatePwd(Authentication authentication, @RequestBody ChangePasswordRequest pwd){
        String username = authentication.getName();
        userService.updatePwd(username,pwd);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body("Đổi mật khẩu thành công");
    }

    @DeleteMapping("/delete/{id}")
    public String removeUser(@PathVariable("id") Long id) {
        if(userService.deleteById(id)){
            return "Delete succes";
        }
        return "cannot delete";
    }

}
