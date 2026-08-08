package com.girija.service;

import com.girija.payload.request.SignupDto;
import com.girija.payload.response.AuthResponse;

public interface  AuthService {

    AuthResponse login(String username, String password) throws Exception;
    AuthResponse signup(SignupDto req) throws Exception;
    AuthResponse getAccessTokenFromRefreshToken(String refreshToken) throws Exception;

}
