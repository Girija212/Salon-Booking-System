package com.girija.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.girija.payload.request.LoginDto;
import com.girija.payload.request.SignupDto;
import com.girija.payload.response.AuthResponse;
import com.girija.service.AuthService;


@RestController
@RequestMapping("/auth")
public class AuthContoller {

    private final AuthService authService;

    public AuthContoller(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(
        @RequestBody SignupDto req
    )throws Exception{
        AuthResponse res=authService.signup(req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
        @RequestBody LoginDto req
    )throws Exception{
        AuthResponse res=authService.login(req.getEmail(), req.getPassword());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/access-token/refresh-token/{refreshToken}")
    public ResponseEntity<AuthResponse> getAccessToken(
        @PathVariable String refreshToken
    )throws Exception{
        AuthResponse res=authService.getAccessTokenFromRefreshToken(refreshToken);
        return ResponseEntity.ok(res);
    }

    
}
