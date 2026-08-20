# Salon Booking System

Salon Booking System is a Java 21, Spring Boot microservices project for managing salons, service categories, service offerings, bookings, users, and payments.

At the moment, this repository contains the backend services, Docker Compose setup, project assets, and a few troubleshooting/setup guides. A frontend application is not present in this repo yet.

## Current Project Snapshot

- Microservices-based backend using Spring Boot
- API Gateway with Spring Cloud Gateway
- Service discovery with Eureka Server
- Separate MySQL database per business service
- Keycloak-based authentication setup for the user service
- Payment service prepared for Razorpay and Stripe integration
- Docker Compose file available for local container-based startup
- Jib plugin configured in services for container image builds

## Repository Structure

```text
Salon Booking System/
|-- Assets/
|   |-- salon images/
|   `-- service images/
|-- microservices/
|   |-- booking-service/
|   |-- category-service/
|   |-- docker-compose/default/
|   |-- eureka-server/
|   |-- gateway-server/
|   |-- payment-service/
|   |-- saloon-service/
|   |-- service-offering/
|   `-- user-service/
|-- DEBUG_401_ERROR_ANALYSIS.md
|-- KEYCLOAK_SETUP_GUIDE.md
|-- QUICK_FIX_GUIDE.md
`-- README.md
```

## Architecture Overview

The system is organized around independently deployable Spring Boot services:

- `eureka-server`: service registry for discovery
- `gateway-server`: single entry point for routing external API requests
- `user-service`: user management and authentication-related flows
- `saloon-service`: salon profile and salon search management
- `category-service`: salon service categories
- `service-offering`: services offered by salons
- `booking-service`: booking creation, status management, slot lookup, and reporting
- `payment-service`: payment order creation and payment lookup

## Service Ports

| Service | Port |
|---|---:|
| Gateway Server | `5000` |
| Eureka Server | `8070` |
| User Service | `9090` |
| Saloon Service | `9091` |
| Category Service | `9092` |
| Service Offering | `9093` |
| Booking Service | `9094` |
| Payment Service | `9095` |
| Keycloak | `8080` |

## Database Containers in Docker Compose

Each main business service uses its own MySQL database container:

| Database Container | Host Port | Database |
|---|---:|---|
| `userdb` | `3301` | `userdb_yt` |
| `bookingdb` | `3302` | `bookingdb_yt` |
| `categorydb` | `3303` | `categorydb_yt` |
| `paymentdb` | `3304` | `paymentdb_yt` |
| `saloondb` | `3305` | `saloondb_yt` |
| `servicesdb` | `3307` | `servicesdb_yt` |

## API Routing Through Gateway

The API Gateway routes requests to services using these main paths:

- `/auth/**`, `/api/users/**`, `/api/admin/users/**`, `/users/**` -> `user-service`
- `/salons/**`, `/api/salons/**`, `/api/admin/salons/**` -> `saloon-service`
- `/api/categories/**` -> `category-service`
- `/api/service-offering/**` -> `service-offering`
- `/api/bookings/**` -> `booking-service`
- `/api/payments/**` -> `payment-service`

## Main Features Implemented So Far

### User Service

- Signup
- Login
- Refresh access token
- Basic user CRUD endpoints
- Keycloak integration configuration

Main routes:

- `POST /auth/signup`
- `POST /auth/login`
- `GET /auth/access-token/refresh-token/{refreshToken}`
- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{userId}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`

### Saloon Service

- Create salon
- Update salon
- Get all salons
- Get salon by id
- Search salons
- Get salon by owner

Main routes:

- `POST /api/salons`
- `PUT /api/salons/{salonId}`
- `GET /api/salons`
- `GET /api/salons/{salonId}`
- `GET /api/salons/search`
- `GET /api/salons/owner`

### Category Service

- Create category for salon owner
- Delete category
- Get categories by salon
- Get category by id

Main routes:

- `POST /api/categories/salon-owner`
- `DELETE /api/categories/salon-owner/{id}`
- `GET /api/categories/salon/{id}`
- `GET /api/categories/{id}`

### Service Offering

- Create service offering
- Update service offering
- Get service offerings by salon
- Get service offering by id
- Get service offering list by category or related id

Main routes:

- `POST /api/service-offering/salon-owner`
- `POST /api/service-offering/salon-owner/{id}`
- `GET /api/service-offering/salon/{salonId}`
- `GET /api/service-offering/{id}`
- `GET /api/service-offering/list/{id}`

### Booking Service

- Create booking
- Get customer bookings
- Get salon bookings
- Get booking by id
- Update booking status
- Check available slots by salon and date
- Generate booking report

Main routes:

- `POST /api/bookings`
- `GET /api/bookings/customer`
- `GET /api/bookings/salon`
- `GET /api/bookings/{bookingid}`
- `PUT /api/bookings/{bookingid}/status`
- `GET /api/bookings/slots/salon/{salonId}/date/{date}`
- `GET /api/bookings/report`

### Payment Service

- Create payment order
- Get payment by order id
- Razorpay and Stripe dependency setup included

Main routes:

- `POST /api/payments/create`
- `GET /api/payments/{paymentOrderId}`

## Technology Stack

- Java 21
- Spring Boot 3.x
- Spring Data JPA
- Spring Web
- Spring Validation
- Spring Boot Actuator
- Spring Cloud Gateway
- Netflix Eureka
- MySQL
- Lombok
- Maven Wrapper
- Docker Compose
- Keycloak
- Razorpay SDK
- Stripe SDK

## Running the Project Locally

### Option 1: Using Docker Compose

The repository includes a Docker Compose file at:

- `microservices/docker-compose/default/docker-compose.yml`

This Compose setup includes:

- MySQL containers for each service
- Keycloak
- Eureka Server
- All backend microservices
- Gateway Server

Example command:

```powershell
cd microservices/docker-compose/default
docker compose up -d
```

### Option 2: Running Services Individually

Prerequisites:

- Java 21
- Maven or Maven Wrapper
- MySQL
- Docker Desktop if you want Keycloak/containerized dependencies

Suggested startup order:

1. Start MySQL databases
2. Start Keycloak
3. Start `eureka-server`
4. Start `gateway-server`
5. Start the remaining microservices

Example:

```powershell
cd microservices/eureka-server
.\mvnw.cmd spring-boot:run
```

Repeat the same pattern for each service directory.

## Health and Discovery

- Eureka dashboard: `http://localhost:8070`
- Gateway base URL: `http://localhost:5000`

Several services include Spring Boot Actuator health checks, and Docker Compose also uses health checks for container startup dependencies.

## Configuration Notes

- Local `application.yml` files point to MySQL on `localhost`
- Docker Compose overrides service connection details with container environment variables
- `user-service` contains Keycloak configuration placeholders and defaults
- `payment-service` contains placeholder values for Razorpay and Stripe credentials

## Existing Documentation in Repository

- `KEYCLOAK_SETUP_GUIDE.md`: Keycloak setup steps
- `DEBUG_401_ERROR_ANALYSIS.md`: authentication troubleshooting notes
- `QUICK_FIX_GUIDE.md`: quick issue-resolution notes

## Current Status

Based on the repository contents as of August 13, 2026, the project currently appears to be:

- Focused on backend microservices
- Structured for local development and Docker-based startup
- Ready for continued API development and integration testing
- Partially integrated with authentication and payments
- Missing a root-level consolidated developer guide until this README

## Notes

- The service name is spelled `saloon-service` in the codebase. This README keeps that naming where it refers to actual module names.
- Some credentials and secrets are currently present in configuration files and Docker Compose. For production use, they should be moved to secure environment management.
