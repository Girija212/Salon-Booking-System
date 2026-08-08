package com.girija.service.imp;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.girija.model.User;
import com.girija.payload.request.SignupDto;
import com.girija.payload.response.AuthResponse;
import com.girija.payload.response.TokenResponse;
import com.girija.repository.UserRepository;
import com.girija.service.AuthService;
import com.girija.service.KeyclockService;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final KeyclockService keyclockService;

    public AuthServiceImpl(KeyclockService keycloakUserService, UserRepository userRepository) {
        this.keyclockService = keycloakUserService;
        this.userRepository = userRepository;
    }

    @Override
    public AuthResponse login(String username, String password) throws Exception {
        TokenResponse tokenResponse = keyclockService.getAdminAccessToken(
                username,
                password,
                "password",
                null);
        AuthResponse response = new AuthResponse();
        response.setTitle("Welcome Back " + username);
        response.setMessage("login success");
        response.setJwt(tokenResponse.getAccessToken());
        response.setRefresh_token(tokenResponse.getRefreshToken());
        return response;
    }

    @Override
    public AuthResponse signup(SignupDto req) throws Exception {
        keyclockService.createUser(req);

        User createdUser = new User();
        createdUser.setEmail(req.getEmail());
        createdUser.setCreatedAt(LocalDateTime.now());
        createdUser.setFullname(req.getFullName());                                                                                                                                     
        createdUser.setUsername(req.getUsername());
        createdUser.setRole(req.getRole());
        userRepository.save(createdUser);

        TokenResponse tokenResponse = keyclockService.getAdminAccessToken(
                req.getUsername(),
                req.getPassword(),
                "password",
                null);

        AuthResponse response = new AuthResponse();
        response.setTitle("Welcome " + createdUser.getEmail());
        response.setMessage("Register success");
        response.setJwt(tokenResponse.getAccessToken());
        response.setRefresh_token(tokenResponse.getRefreshToken());
        return response;
    }

    @Override
    public AuthResponse getAccessTokenFromRefreshToken(String refreshToken) throws Exception {
        TokenResponse tokenResponse = keyclockService.getAdminAccessToken(
                null,
                null,
                "refresh_token",
                refreshToken);
        AuthResponse response = new AuthResponse();

        response.setMessage("Access token received");
        response.setJwt(tokenResponse.getAccessToken());
        response.setRefresh_token(tokenResponse.getRefreshToken());
        return response;
    }

}