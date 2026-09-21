package com.utc.smartapartment.service.authentication.impl;

import com.nimbusds.jose.JOSEException;
import com.utc.smartapartment.Enum.UserStatus;
import com.utc.smartapartment.exception.InvalidCredentialsException;
import com.utc.smartapartment.exception.ResourceNotFoundException;
import com.utc.smartapartment.dto.auth.AuthenticationRequestDTO;
import com.utc.smartapartment.dto.auth.AuthenticationResponseDTO;
import com.utc.smartapartment.dto.auth.LogoutRequestDTO;
import com.utc.smartapartment.entity.InvalidateToken;
import com.utc.smartapartment.repository.InvalidatedTokenRepository;
import com.utc.smartapartment.repository.UserRepository;
import com.utc.smartapartment.service.authentication.iAuthenticationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.Date;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE , makeFinal = true)
public class AuthenticationService implements iAuthenticationService {
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    JwtService jwtService;
    InvalidatedTokenRepository invalidatedTokenRepository;

    @NonFinal
    @Value("${jwt.key}")
    protected String KEY_SIGN;

    @Override
    public AuthenticationResponseDTO authentication(AuthenticationRequestDTO auth) {
        var user = userRepository.findByUsername(auth.getUsername()).orElseThrow(
                ()-> new ResourceNotFoundException("Không tìm thấy tài khoản : " + auth.getUsername()));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("Tài khoản đã bị vô hiệu hóa!");
        }
        boolean authenticated = passwordEncoder.matches(
                auth.getPassword(),
                user.getPassword()
        );



        if (!authenticated) {
            throw new InvalidCredentialsException("Sai username hoặc password");
        }

        var token = jwtService.generateToken(auth.getUsername(),user.getRole().getName(),user.getId());

        return AuthenticationResponseDTO.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    public void logout(LogoutRequestDTO token) throws ParseException, JOSEException {
        var signToken = jwtService.verifyTokenLogout(token.getToken());
        String idJwt = signToken.getJWTClaimsSet().getJWTID();
        Date expityTime = signToken.getJWTClaimsSet().getExpirationTime();

        InvalidateToken invalidateToken = InvalidateToken.builder()
                .Id(idJwt)
                .expiryTime(expityTime)
                .build();

        invalidatedTokenRepository.save(invalidateToken);

    }

//    public SignedJWT verifyTokenLogout(String token) throws JOSEException, ParseException {
//
//        JWSVerifier jwsVerifier = new MACVerifier(KEY_SIGN.getBytes());
//
//        SignedJWT signedJWT = SignedJWT.parse(token);
//
//        Date expiredTime = signedJWT.getJWTClaimsSet().getExpirationTime();
//
//        var verified = signedJWT.verify(jwsVerifier);
//
//        if(!(verified && expiredTime.after(new Date()))){
//            throw new InvalidTokenException(
//                    "Token không hợp lệ hoặc đã hết hạn"
//            );
//        }
//
//        return signedJWT;
//    }

}
