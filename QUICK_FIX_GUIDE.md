# Quick Action Plan - Fix 401 Error

## Root Cause
❌ **Keycloak authentication server is missing from docker-compose.yml**

Your microservices try to authenticate users via Keycloak, but the container isn't running.

---

## What I've Done ✅

1. **Added Keycloak to docker-compose.yml**
   - Added `keycloakdb` (MySQL database for Keycloak)
   - Added `keycloak` service
   - Updated `user-service` to depend on Keycloak

2. **Added Keycloak configuration to application.yml**
   - Base URL, client ID, secrets, credentials

3. **Created detailed setup guides**
   - `DEBUG_401_ERROR_ANALYSIS.md` - Full analysis
   - `KEYCLOAK_SETUP_GUIDE.md` - Setup instructions

---

## Next Steps (You Need To Do)

### Step 1: Start Keycloak (5 minutes)
```bash
cd microservices/docker-compose/default
docker-compose up -d keycloakdb keycloak

# Wait 30-60 seconds for full startup
docker logs -f keycloak
# Look for: "Keycloak X.X.X started in XXXXms"
```

### Step 2: Configure Keycloak (10 minutes)
```
1. Open: http://localhost:8080/admin
2. Username: admin
3. Password: admin
4. Follow steps in KEYCLOAK_SETUP_GUIDE.md (Steps 2-7)
```

Key things to create in Keycloak:
- Client: `salon-booking-client`
- Roles: `CUSTOMER`, `SALON_OWNER`, `ADMIN`
- Admin user: `admin@gmail.com` with password `admin`

### Step 3: Test Signup (2 minutes)
```bash
# After Keycloak is configured
curl -X POST http://localhost:5000/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test User",
    "email": "test@example.com", 
    "password": "Test123",
    "username": "testuser",
    "role": "CUSTOMER"
  }'
```

Expected: ✅ 200 OK with access token (not 401 error)

---

## Files Modified

- ✅ `microservices/docker-compose/default/docker-compose.yml`
- ✅ `microservices/user-service/src/main/resources/application.yml`
- ✅ Created: `DEBUG_401_ERROR_ANALYSIS.md`
- ✅ Created: `KEYCLOAK_SETUP_GUIDE.md`

---

## Why This Fixes Your Error

| Before | After |
|--------|-------|
| ❌ No Keycloak running | ✅ Keycloak runs on port 8080 |
| ❌ Request to non-existent server | ✅ Server responds to auth requests |
| ❌ 401 Unauthorized "no body" | ✅ Proper token exchange works |
| ❌ User signup fails | ✅ User signup succeeds |

---

## Common Issues & Fixes

| Issue | Fix |
|-------|-----|
| "Connection refused" | Start Keycloak: `docker-compose up -d keycloak` |
| Still getting 401 | Wait 60 seconds, Keycloak might still be initializing |
| Keycloak not starting | Check logs: `docker logs keycloak` |
| Database error | Restart: `docker-compose down -v keycloakdb keycloak` then up |

---

## Verify It's Working

```bash
# 1. Check Keycloak is running
curl http://localhost:8080/health
# Should return: {"status":"UP"}

# 2. Test token endpoint
curl -X POST http://localhost:8080/realms/master/protocol/openid-connect/token \
  -d "client_id=salon-booking-client&client_secret=VKCyzrsHiKO5AK2DjKdNfEcPkvOU6IHg&grant_type=password&username=admin@gmail.com&password=admin"
# Should return JSON with access_token

# 3. Try signup
curl -X POST http://localhost:5000/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Test","email":"test@test.com","password":"Test123","username":"test","role":"CUSTOMER"}'
# Should return 200 OK with token
```

---

## Estimated Time
- Installation: 5 minutes
- Configuration: 10 minutes  
- Testing: 2 minutes
- **Total: ~17 minutes**

---

## Need Help?

1. **Check logs**: `docker logs keycloak`
2. **Read detailed guide**: `KEYCLOAK_SETUP_GUIDE.md`
3. **Read analysis**: `DEBUG_401_ERROR_ANALYSIS.md`

---

**Summary:** The 401 error happens because Keycloak (your auth server) isn't running. Add it to docker-compose, start it, configure it, and signup will work! ✨
