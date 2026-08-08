# Keycloak Setup Guide - Salon Booking System

## Quick Start

### 1. Start Keycloak with Docker Compose

```bash
cd microservices/docker-compose/default
docker-compose up -d keycloakdb keycloak
```

**Wait 30-60 seconds** for Keycloak to fully start (check logs):
```bash
docker logs -f keycloak
```

Look for: `Keycloak X.X.X started in XXXX ms`

### 2. Access Keycloak Admin Console

**URL:** [http://localhost:8080/admin](http://localhost:8080/admin)

**Credentials:**
- Username: `admin`
- Password: `admin`

---

## Step-by-Step Configuration

### Step 1: Select/Create Realm

1. In top-left corner, click dropdown showing "master"
2. If "master" realm doesn't exist, click "Create realm"
3. Click "master" to select it

### Step 2: Create Client

1. Navigate to **Clients** (left sidebar)
2. Click **Create client**
3. Fill in:
   - **Client ID:** `salon-booking-client`
   - **Client Protocol:** `openid-connect` (default)
   - **Access Type:** `Confidential`
4. Click **Save**

### Step 3: Configure Client Settings

After creating the client, configure:

1. **Access tab:**
   - Standard flow enabled: ✓
   - Implicit flow enabled: ✓
   - Direct access grants enabled: ✓
   - Service accounts enabled: ✓

2. **Credentials tab:**
   - Copy the **Client Secret**
   - Update this in `KeyclockService.java` (if different from `VKCyzrsHiKO5AK2DjKdNfEcPkvOU6IHg`)

3. **Valid redirect URIs:**
   - Add: `http://localhost:5000/*`
   - Add: `http://localhost:3000/*` (for frontend)

4. Click **Save**

### Step 4: Create Roles

1. Navigate to **Realm roles** (left sidebar)
2. Click **Create role**
3. Create the following roles:

   **Role 1:**
   - Role name: `CUSTOMER`
   - Save

   **Role 2:**
   - Role name: `SALON_OWNER`
   - Save

   **Role 3:**
   - Role name: `ADMIN`
   - Save

### Step 5: Create Admin User

1. Navigate to **Users** (left sidebar)
2. Click **Add user**
3. Fill in:
   - **Username:** `admin@gmail.com`
   - **Email:** `admin@gmail.com`
   - **First name:** `Admin`
   - **Last name:** `User`
   - **Email verified:** ON
   - **User enabled:** ON
4. Click **Create**

### Step 6: Set Admin User Password

1. Click on the newly created user
2. Go to **Credentials** tab
3. Click **Set password**
4. Enter password: `admin`
5. **Temporary:** OFF (so it doesn't require password change on first login)
6. Click **Set password**

### Step 7: Assign Roles to Admin User

1. Still in the admin user profile, go to **Role mappings** tab
2. Under **Client Roles**, select `salon-booking-client`
3. Select available roles:
   - ADMIN
   - SALON_OWNER
   - CUSTOMER
4. Click **Add selected**

### Step 8: Configure Client Scopes

1. Navigate to **Client scopes** (left sidebar)
2. Click **Create client scope**
3. Fill in:
   - **Name:** `openid`
   - **Protocol:** `openid-connect`
4. Click **Save**
5. Repeat for: `email` and `profile`

Then add these scopes to your client:
1. Go to **Clients** → `salon-booking-client`
2. Go to **Client scopes** tab
3. Under "Default Client Scopes", add: `openid`, `email`, `profile`

---

## Verify Configuration

### Test 1: Check Keycloak Health

```bash
curl http://localhost:8080/health
```

Expected response: `{"status": "UP"}`

### Test 2: Test Token Endpoint

```bash
curl -X POST http://localhost:8080/realms/master/protocol/openid-connect/token \
  -d "client_id=salon-booking-client" \
  -d "client_secret=VKCyzrsHiKO5AK2DjKdNfEcPkvOU6IHg" \
  -d "grant_type=password" \
  -d "username=admin@gmail.com" \
  -d "password=admin" \
  -d "scope=openid email profile"
```

Expected response: JSON with `access_token`, `refresh_token`, etc.

### Test 3: Test Signup Endpoint

```bash
curl -X POST http://localhost:5000/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test User",
    "email": "test@example.com",
    "password": "TestPass123",
    "username": "testuser",
    "role": "CUSTOMER"
  }'
```

Expected response: Status 200 with auth token (not 401)

---

## Troubleshooting

### Issue: 401 Unauthorized still happening

**Causes:**
1. Keycloak not fully started yet (wait longer)
2. Client secret doesn't match (check exact value)
3. Client not configured for "password" grant type
4. Admin user doesn't exist or password is wrong

**Fix:**
```bash
# Check Keycloak logs
docker logs keycloak

# Restart Keycloak
docker restart keycloak

# Wait 30-60 seconds before testing
```

### Issue: Connection refused to http://localhost:8080

**Cause:** Keycloak container not running

**Fix:**
```bash
docker-compose up -d keycloak
docker logs -f keycloak
```

### Issue: MySQL connection error

**Cause:** keycloakdb not running or not healthy

**Fix:**
```bash
docker-compose up -d keycloakdb
docker logs keycloakdb
```

### Issue: Database already exists

Keycloak might have created the database. If you need to reset:

```bash
docker-compose down -v keycloakdb keycloak
docker-compose up -d keycloakdb keycloak
```

---

## Complete Docker Compose up Command

To start all services including Keycloak:

```bash
cd microservices/docker-compose/default
docker-compose up -d
```

**Startup Order (automatic):**
1. MySQL databases start
2. Keycloak database initializes
3. Keycloak starts (waits for database health check)
4. Other services start (after waiting for Keycloak health check)

---

## API Configuration After Setup

Once Keycloak is configured, users can:

1. **Sign up** at: `POST http://localhost:5000/auth/signup`
2. **Login** at: `POST http://localhost:5000/auth/login`
3. **Refresh token** at: `GET http://localhost:5000/auth/access-token/refresh-token/{refreshToken}`

---

## File Changes Made

1. ✓ `microservices/docker-compose/default/docker-compose.yml`
   - Added `keycloakdb` service
   - Added `keycloak` service
   - Added `depends_on: keycloak` to user-service

2. ✓ `microservices/user-service/src/main/resources/application.yml`
   - Added Keycloak configuration properties

3. ⏳ Next: Update `KeyclockService.java` to use @Value annotations (optional, improves security)

---

## Security Notes

⚠️ **Production Recommendations:**

1. Don't hardcode passwords in `application.yml`
2. Use environment variables instead:
   ```yaml
   keycloak:
     client-secret: ${KEYCLOAK_CLIENT_SECRET}
     admin-password: ${KEYCLOAK_ADMIN_PASSWORD}
   ```

3. Use a secure vault (HashiCorp Vault, Azure Key Vault, etc.)
4. Change default admin password from `admin`
5. Enable HTTPS for Keycloak in production
6. Use strong client secrets (current one is just for demo)

---

## References

- Keycloak Documentation: https://www.keycloak.org/documentation
- Keycloak Admin API: https://www.keycloak.org/docs/latest/server_admin/
- OpenID Connect: https://openid.net/connect/
