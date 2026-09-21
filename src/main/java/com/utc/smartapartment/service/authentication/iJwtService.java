package com.utc.smartapartment.service.authentication;

import com.nimbusds.jose.JOSEException;
import com.utc.smartapartment.dto.auth.VerifyResponseDTO;
import com.utc.smartapartment.dto.auth.VerifyTokenDTO;

import java.text.ParseException;

public interface iJwtService {
    String generateToken(String username,String namerole,Long id);
    VerifyResponseDTO verifyToken(VerifyTokenDTO request) throws JOSEException, ParseException; // dung cho logout
}
