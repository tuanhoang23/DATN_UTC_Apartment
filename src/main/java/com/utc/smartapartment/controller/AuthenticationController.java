package com.utc.smartapartment.controller;


import com.nimbusds.jose.JOSEException;
import com.utc.smartapartment.dto.auth.*;
import com.utc.smartapartment.dto.respone.ApiResponse;
import com.utc.smartapartment.service.authentication.iAuthenticationService;
import com.utc.smartapartment.service.authentication.iJwtService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class AuthenticationController {

    iAuthenticationService authenticationService;
    iJwtService jwtService;

    @PostMapping("/login")
    AuthenticationResponseDTO authen(@RequestBody AuthenticationRequestDTO request ){
        return authenticationService.authentication(request);
    }

    @PostMapping("/verify")
    VerifyResponseDTO authen(@RequestBody VerifyTokenDTO token ) throws JOSEException, ParseException {
        return jwtService.verifyToken(token);
    }
//    @PostMapping("/logout")
//    void logout(@RequestBody LogoutRequestDTO token) throws ParseException, JOSEException {
//        authenticationService.logout(token);
//
//
//    }
    @PostMapping("/logout")
    ResponseEntity<String> logout(@RequestBody LogoutRequestDTO token) throws ParseException, JOSEException {
        authenticationService.logout(token);
          return ResponseEntity
                .status(HttpStatus.OK)
                .body("Logout successfully");
    }
}
