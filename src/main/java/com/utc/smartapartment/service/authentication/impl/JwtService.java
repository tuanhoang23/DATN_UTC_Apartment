package com.utc.smartapartment.service.authentication.impl;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.utc.smartapartment.exception.InvalidTokenException;
import com.utc.smartapartment.exception.JwtCreationException;
import com.utc.smartapartment.dto.auth.VerifyResponseDTO;
import com.utc.smartapartment.dto.auth.VerifyTokenDTO;
import com.utc.smartapartment.repository.InvalidatedTokenRepository;
import com.utc.smartapartment.service.authentication.iJwtService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class JwtService implements iJwtService {

    InvalidatedTokenRepository invalidatedTokenRepository;

    @NonFinal
    @Value("${jwt.key}")
    protected String KEY ;

    public String generateToken(String username,String namerole,Long id) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(username)
                .issuer("smart-apartment")
                .issueTime(new Date())
                .expirationTime(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .claim("role",namerole)
                .claim("userId",id)
                .jwtID(UUID.randomUUID().toString())
                .build();

        Payload payload = new Payload(claims.toJSONObject());
        JWSObject jwsObject = new JWSObject(header,payload);
        try {
            jwsObject.sign(new MACSigner(KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            throw new JwtCreationException("cannot creat key"+"\n",e);
        }

    }

    @Override
    public VerifyResponseDTO verifyToken(VerifyTokenDTO request) throws JOSEException, ParseException {
        var token = request.getToken();

        verifyTokenLogout(request.getToken());
        boolean isValid = true;

        try {
            verifyTokenLogout(token);
        } catch (RuntimeException e) {
            isValid = false;
        }
        return VerifyResponseDTO.builder()
                .valid(isValid)
                .build();
    }

    public SignedJWT verifyTokenLogout(String token) throws JOSEException, ParseException {

        JWSVerifier jwsVerifier = new MACVerifier(KEY.getBytes());

        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expiredTime = signedJWT.getJWTClaimsSet().getExpirationTime();

        var verified = signedJWT.verify(jwsVerifier);

        if(!(verified && expiredTime.after(new Date()))){
            throw new InvalidTokenException(
                    "Token không hợp lệ hoặc đã hết hạn"
            );
        }

        if(invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())) {
            throw new InvalidTokenException(
                    "Vui lòng đăng nhập"
            );
        }

        return signedJWT;
    }
}
