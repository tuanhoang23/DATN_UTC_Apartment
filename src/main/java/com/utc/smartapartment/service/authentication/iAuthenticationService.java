package com.utc.smartapartment.service.authentication;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;
import com.utc.smartapartment.dto.auth.*;

import java.text.ParseException;

public interface iAuthenticationService {

    AuthenticationResponseDTO authentication(AuthenticationRequestDTO auth);
    public void logout(LogoutRequestDTO token) throws ParseException, JOSEException;

}
