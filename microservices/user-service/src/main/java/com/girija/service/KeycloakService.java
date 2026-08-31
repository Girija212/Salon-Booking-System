package com.girija.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.girija.payload.dto.KeycloakRole;
import com.girija.payload.dto.KeycloakUserDTO;
import com.girija.payload.dto.KeycloakUserinfo;
import com.girija.payload.request.Credential;
import com.girija.payload.request.SignupDto;
import com.girija.payload.request.UserRequest;
import com.girija.payload.response.TokenResponse;

@Service
public class KeycloakService {

    private static final String KEYCLOAK_BASE_URL  = "http://localhost:8080";
    private static final String KEYCLOAK_ADMIN_API = KEYCLOAK_BASE_URL + "/admin/realms/master/users";
    private static final String TOKEN_URL          = KEYCLOAK_BASE_URL + "/realms/master/protocol/openid-connect/token";
    private static final String CLIENT_ID          = "salon-booking-client";
    private static final String CLIENT_SECRET      = "V5zpHlIdnY8lsAJSXNp00RwvnxxLpciy";
    private static final String GRANT_TYPE         = "password";
    private static final String SCOPE              = "openid email profile";
    private static final String ADMIN_USERNAME     = "admin@gmail.com";
    private static final String ADMIN_PASSWORD     = "admin";
    private static final String CLIENT_UUID        = "6e8350ca-6406-4791-830c-bd7931b6cfc4";

    private final RestTemplate restTemplate;

    public KeycloakService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void createUser(SignupDto signupDto) throws Exception {
        String accessToken = getAdminAccessToken(
                ADMIN_USERNAME,
                ADMIN_PASSWORD,
                GRANT_TYPE,
                null
        ).getAccessToken();

        Credential credential = new Credential();
        credential.setTemporary(false);
        credential.setType("password");
        credential.setValue(signupDto.getPassword());

        UserRequest userRequest = new UserRequest();
        userRequest.setUsername(signupDto.getUsername());
        userRequest.setEmail(signupDto.getEmail());
        userRequest.setEnabled(true);
        userRequest.setFirstName(signupDto.getFullName());

        if (userRequest.getCredentials() == null) {
            userRequest.setCredentials(new ArrayList<>());
        }
        userRequest.getCredentials().add(credential);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);

        HttpEntity<UserRequest> requestEntity = new HttpEntity<>(userRequest, headers);

        try {
            restTemplate.exchange(
                    KEYCLOAK_ADMIN_API,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            KeycloakUserDTO user = fetchFirstUserByUsername(signupDto.getUsername(), accessToken);
            KeycloakRole role = getRoleByName(CLIENT_UUID, accessToken, signupDto.getRole().toString());

            List<KeycloakRole> roles = new ArrayList<>();
            roles.add(role);

            assignRoleToUser(user.getId(), CLIENT_UUID, roles, accessToken);
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
    }

    public TokenResponse getAdminAccessToken(String username,
                                             String password,
                                             String grantType,
                                             String refreshToken) throws Exception {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("client_id", CLIENT_ID);
        requestBody.add("client_secret", CLIENT_SECRET);
        requestBody.add("grant_type", grantType);
        requestBody.add("scope", SCOPE);

        if ("password".equals(grantType)) {
            requestBody.add("username", username);
            requestBody.add("password", password);
        } else if ("refresh_token".equals(grantType) && refreshToken != null && !refreshToken.isBlank()) {
            requestBody.add("refresh_token", refreshToken);
        }

        HttpEntity<MultiValueMap<String, String>> requestEntity =
                new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<TokenResponse> response = restTemplate.exchange(
                    TOKEN_URL,
                    HttpMethod.POST,
                    requestEntity,
                    TokenResponse.class
            );
            return response.getBody();
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
    }

    public KeycloakRole getRoleByName(String clientId, String token, String role) throws Exception {
        String url = KEYCLOAK_BASE_URL + "/admin/realms/master/clients/" + clientId + "/roles/" + role;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.set("Accept", "application/json");

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        try {
            ResponseEntity<KeycloakRole> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    requestEntity,
                    KeycloakRole.class
            );
            return response.getBody();
        } catch (Exception e) {
            throw new Exception(e.getMessage(), e);
        }
    }

    public KeycloakUserDTO fetchFirstUserByUsername(String username, String token) throws Exception {
        String url = KEYCLOAK_BASE_URL + "/admin/realms/master/users?username=" + username;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<KeycloakUserDTO[]> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    KeycloakUserDTO[].class
            );

            KeycloakUserDTO[] users = response.getBody();
            if (users != null && users.length > 0) {
                return users[0];
            }
            throw new Exception("No users found for username: " + username);
        } catch (Exception e) {
            throw new Exception("Failed to fetch user details: " + e.getMessage(), e);
        }
    }

    public void assignRoleToUser(String userId,
                                 String clientId,
                                 List<KeycloakRole> roles,
                                 String token) throws Exception {
        String url = KEYCLOAK_BASE_URL + "/admin/realms/master/users/" + userId +
                "/role-mappings/clients/" + clientId;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<List<KeycloakRole>> entity = new HttpEntity<>(roles, headers);

        try {
            restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );
        } catch (Exception e) {
            throw new Exception("Failed to assign roles: " + e.getMessage(), e);
        }
    }

    public KeycloakUserinfo fetchUserProfileByJwt(String token) throws Exception {
        String url = KEYCLOAK_BASE_URL + "/realms/master/protocol/openid-connect/userinfo";

        // The incoming value may already contain the "Bearer " prefix (it comes
        // straight from the Authorization header). Strip it so setBearerAuth does
        // not produce a malformed "Bearer Bearer <token>" header (causes 401).
        if (token != null && token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            token = token.substring(7).trim();
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<KeycloakUserinfo> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    KeycloakUserinfo.class
            );
            return response.getBody();
        } catch (Exception e) {
            throw new Exception("Failed to fetch user details: " + e.getMessage(), e);
        }
    }
}