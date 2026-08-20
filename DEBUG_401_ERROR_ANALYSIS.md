# 401 Unauthorized Error Analysis - Salon Booking System

## Error Summary
```
401 Unauthorized on POST request for "http://localhost:8080/realms/master/protocol/openid-connect/token"
URI: /auth/signup
```

## Root Causes Identified

### 1. **PRIMARY ISSUE: Keycloak Server Not Configured**
- ❌ **Keycloak is NOT in docker-compose.yml** - The authentication server is missing entirely
- Your microservices are trying to call: `http://localhost:8080/realms/master/protocol/openid-connect/token`
- But there's no Keycloak container running on that endpoint

### 2. **Secondary Issues in KeyclockService Configuration**

**File:** `microservices/user-service/src/main/java/com/girija/service/KeyclockService.java`

```java
private static final String KEYCLOAK_BASE_URL = "http://localhost:8080";
private static final String KEYCLOAK_ADMIN_API = KEYCLOAK_BASE_URL + "/admin/realms/master/users";
private static final String TOKEN_URL = KEYCLOAK_BASE_URL + "/realms/master/protocol/openid-connect/token";
private static final String CLIENT_ID = "salon-booking-client";
private static final String CLIENT_SECRET = "VKCyzrsHiKO5AK2DjKdNfEcPkvOU6IHg";
private static final String ADMIN_USERNAME = "admin@gmail.com";
private static final String ADMIN_PASSWORD = "admin";
```

**Problems:**
- ❌ CLIENT_SECRET might not match actual Keycloak client configuration
- ❌ ADMIN_USERNAME "admin@gmail.com" - unclear if this is a valid Keycloak user
- ❌ Hardcoded credentials in code (security issue)
- ❌ No validation if Keycloak is running before making requests

### 3. **Signup Flow Sequence**

When user submits signup at `http://localhost:5000/auth/signup`:

```
1. AuthController.signup() 
   ↓
2. AuthServiceImpl.signup()
   ↓
3. KeyclockService.createUser()
   ↓
4. KeyclockService.getAdminAccessToken()  ← FAILS HERE (401)
   └─→ POST to http://localhost:8080/realms/master/protocol/openid-connect/token
       with:
       - client_id: "salon-booking-client"
       - client_secret: "VKCyzrsHiKO5AK2DjKdNfEcPkvOU6IHg"
       - grant_type: "password"
       - username: "admin@gmail.com"
       - password: "admin"
```

## Solutions

### ✅ Solution 1: Add Keycloak to docker-compose.yml (REQUIRED)

Add this service to `microservices/docker-compose/default/docker-compose.yml`:

```yaml
keycloak:
  image: quay.io/keycloak/keycloak:latest
  container_name: keycloak
  ports:
    - "8080:8080"
  environment:
    KEYCLOAK_ADMIN: admin
    KEYCLOAK_ADMIN_PASSWORD: admin
    KC_DB: mysql
    KC_DB_URL: jdbc:mysql://keycloakdb:3306/keycloak
    KC_DB_USERNAME: root
    KC_DB_PASSWORD: Abc:.,052122
    KC_PROXY: edge
  depends_on:
    keycloakdb:
      condition: service_healthy
  healthcheck:
    test: ["CMD", "curl", "--fail", "--silent", "http://localhost:8080/health"]
    interval: 10s
    retries: 10
    start_period: 30s
  networks:
    - girija2122

keycloakdb:
  image: mysql
  container_name: keycloakdb
  ports:
    - "3306:3306"
  environment:
    MYSQL_ROOT_PASSWORD: Abc:.,052122
    MYSQL_DATABASE: keycloak
  healthcheck:
    test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-pAbc:.,052122"]
    interval: 5s
    retries: 10
    start_period: 10s
  networks:
    - girija2122
```

### ✅ Solution 2: Configure Keycloak Client

After Keycloak starts, you need to:

1. **Access Keycloak Admin Console**: `http://localhost:8080/admin`
   - Username: `admin`
   - Password: `admin`

2. **Create Realm** (if not exists): `master`

3. **Create Client**:
   - Client ID: `salon-booking-client`
   - Client Protocol: `openid-connect`
   - Access Type: `Confidential`
   - Enable Client Credentials
   - **IMPORTANT**: Copy the Client Secret and update `KeyclockService.java`

4. **Configure Client Scopes**:
   - Add roles: `CUSTOMER`, `SALON_OWNER`, `ADMIN`
   - Add scope: `openid email profile`

5. **Create Admin User**:
   - Username: `admin@gmail.com` (or change in `KeyclockService.java`)
   - Password: `admin`
   - Assign roles as needed

### ✅ Solution 3: Fix KeyclockService (Security & Configuration)

**Before:** Hardcoded credentials
**After:** Use environment variables or application properties

Update `KeyclockService.java`:

```java
@Service
public class KeyclockService {
    
    @Value("${keycloak.base-url:http://localhost:8080}")
    private String KEYCLOAK_BASE_URL;
    
    @Value("${keycloak.client-id}")
    private String CLIENT_ID;
    
    @Value("${keycloak.client-secret}")
    private String CLIENT_SECRET;
    
    @Value("${keycloak.admin-username}")
    private String ADMIN_USERNAME;
    
    @Value("${keycloak.admin-password}")
    private String ADMIN_PASSWORD;
    
    // Rest of implementation...
}
```

Add to `application.yml` in user-service:

```yaml
keycloak:
  base-url: http://localhost:8080
  client-id: salon-booking-client
  client-secret: ${KEYCLOAK_CLIENT_SECRET}  # From env or secure vault
  admin-username: admin@gmail.com
  admin-password: ${KEYCLOAK_ADMIN_PASSWORD}  # From env
```

### ✅ Solution 4: Add Error Handling

Modify `KeyclockService.getAdminAccessToken()`:

```java
public TokenResponse getAdminAccessToken(String username, String password, 
                                        String grantType, String refreshToken) throws Exception {
    try {
        HttpEntity<MultiValueMap<String, String>> requestEntity = 
            new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<TokenResponse> response = restTemplate.exchange(
            TOKEN_URL,
            HttpMethod.POST,
            requestEntity,
            TokenResponse.class
        );
        
        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new Exception("Keycloak authentication failed: " + 
                response.getStatusCode() + " - " + response.getBody());
        }
        return response.getBody();
        
    } catch (HttpClientErrorException e) {
        if (e.getStatusCode().value() == 401) {
            throw new Exception("Invalid client credentials or user credentials. " +
                "Status: 401 Unauthorized. Message: " + e.getMessage());
        }
        throw new Exception("Keycloak request failed: " + e.getMessage());
    } catch (Exception e) {
        throw new Exception("Failed to get access token from Keycloak: " + e.getMessage());
    }
}
```

## Testing Checklist

- [ ] Keycloak container is running on port 8080
- [ ] MySQL database for Keycloak is created
- [ ] Client `salon-booking-client` is created in Keycloak
- [ ] Client Secret matches `KeyclockService.java`
- [ ] Admin user `admin@gmail.com` with password `admin` exists
- [ ] Roles (CUSTOMER, SALON_OWNER, ADMIN) are created
- [ ] Try signup again with test data:
  ```json
  {
    "fullName": "Test User",
    "email": "test@example.com",
    "password": "Test@1234",
    "username": "testuser",
    "role": "CUSTOMER"
  }
  ```

## Quick Verification Commands

```bash
# Check if Keycloak is running
curl http://localhost:8080/health

# Check if token endpoint is accessible
curl http://localhost:8080/realms/master/protocol/openid-connect/token

# View Keycloak logs
docker logs keycloak
```

---

**Priority**: Add Keycloak to docker-compose immediately (Solution 1) - it's the root cause of all 401 errors.
