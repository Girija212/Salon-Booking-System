package com.girija.payload.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupDto {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String username;
    private String role;
}
