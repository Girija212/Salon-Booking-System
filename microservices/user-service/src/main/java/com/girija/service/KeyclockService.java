package com.girija.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.girija.payload.dto.Credential;
import com.girija.payload.dto.SignupDto;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class KeyclockService {

    private static final String KEYCLOAK_BASE_URL = "http://localhost:8080";
    private static final String KEYCLOAK_ADMIN_API = KEYCLOAK_BASE_URL + "/admin/realms/master/users";
    private static final String TOKEN_URL = KEYCLOAK_BASE_URL + "/realms/master/protocol/openid-connect/token";
    private static final String CLIENT_ID = "salon-booking-client";
    private static final String CLIENT_SECRET = "VKCyzrsHiKO5AK2DjKdNfEcPkvOU6IHg";
    private static final String GRANT_TYPE = "password";
    private static final String SCOPE = "openid email profile";
    private static final String ADMIN_USERNAME = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "admin";
    private static final String KEYCLOAK_CLIENT_UUID = "2561f886-2f67-4c5e-aa17-4be26b1a383a";

    private final RestTemplate restTemplate;

    public void createUser(SignupDto signupDto) throws Exception {
        
        Credential credential = new Credential();
        credential.setTemporary(false);
        credential.setType("password");
        credential.setValue(signupDto.getPassword());
    }

    
}
