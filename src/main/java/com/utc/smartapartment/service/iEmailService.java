package com.utc.smartapartment.service;

public interface iEmailService {
    public void sendAccountCreatedEmail(
            String email,
            String username,
            String password,
            String fullName
    );
}
