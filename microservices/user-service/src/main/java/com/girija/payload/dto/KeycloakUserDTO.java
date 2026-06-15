package com.girija.payload.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KeycloakUserDTO {

    private String id;
    private String username;
    private String email;
}
