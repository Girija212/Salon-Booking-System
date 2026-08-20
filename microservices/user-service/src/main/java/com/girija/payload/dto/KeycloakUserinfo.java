package com.girija.payload.dto;

public class KeycloakUserinfo {

    private String sub;
    private String email;
    private String preferred_username;
    public String getSub() {
        return sub;
    }
    public void setSub(String sub) {
        this.sub = sub;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getPreferred_username() {
        return preferred_username;
    }
    public void setPreferred_username(String preferred_username) {
        this.preferred_username = preferred_username;
    }
}
