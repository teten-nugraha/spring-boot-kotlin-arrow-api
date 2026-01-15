# kt-arrow-api

Kotlin + Spring Boot API demonstrating functional error handling with Arrow, JWT authentication, and PostgreSQL persistence.

## Overview
- Spring Boot 3.5, Kotlin, JDK 21
- JWT auth with access/refresh tokens
- Role-based authorization (ADMIN, MANAGER, USER)
- JPA/Hibernate with PostgreSQL
- Arrow Either for domain/result handling

## Tech Stack
- Spring Boot Actuator, Web, Security, Data JPA, Validation
- Arrow Core
- JJWT (io.jsonwebtoken)
- Gradle Kotlin DSL, Spotless formatting

## Requirements
- Java 21
- PostgreSQL running locally
  - Database: `kotlin-arrow`
  - Default credentials: `root`/`root` (change for production)
- Configure JWT settings in application properties

## Configuration
Edit the application configuration at:
- [application.yml](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/resources/application.yml)

Key properties:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/kotlin-arrow
    username: root
    password: root
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        format_sql: true
server:
  port: 8080
security:
  jwt:
    issuer: demo-api
    secret: change-this-very-long-secret-at-least-256-bits
    access-exp-minutes: 30
```
Notes:
- Change `security.jwt.secret` to a strong, at least 256-bit secret.
- `ddl-auto: update` is convenient for dev; use migrations for production.

## Getting Started

### Run (Development)
```bash
./gradlew bootRun
```
Main class: [KtArrowApiApplication.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/KtArrowApiApplication.kt)

### Build and Run JAR
```bash
./gradlew build
java -jar build/libs/kt-arrow-api-0.0.1-SNAPSHOT.jar
```

### Tests
```bash
./gradlew test
```

### Code Style
Spotless is configured for Kotlin. To format:
```bash
./gradlew spotlessApply
```

## API Summary
Security configuration: [SecurityConfig.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/security/SecurityConfig.kt)
- Public: `/api/auth/**`
- Requires roles:
  - `/api/admin/**` → ADMIN
  - `/products/**` → ADMIN or MANAGER
- All other routes require authentication
- Authorization header: `Authorization: Bearer <access_token>`

### Auth Endpoints
Controller: [AuthController.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/controller/AuthController.kt)
- POST `/api/auth/register`
  - Body: `{ "username": "...", "password": "...", "email": "...", "roles": ["USER"] }`
- POST `/api/auth/login`
  - Body: `{ "username": "...", "password": "..." }`
  - Response: `{ "accessToken": "...", "refreshToken": "...", "tokenType": "Bearer", "expiresIn": <seconds> }`
- POST `/api/auth/refresh`
  - Body: `{ "refreshToken": "..." }`
  - Issues new access and rotated refresh token
- POST `/api/auth/logout`
  - Body: `{ "refreshToken": "..." }`
  - Revokes the refresh token

JWT service: [JwtService.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/security/JwtService.kt)  
JWT filter: [JwtAuthFilter.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/security/JwtAuthFilter.kt)

### Users Endpoints
Controller: [UserController.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/controller/UserController.kt)
- GET `/api/users` → List users
- GET `/api/users/{id}` → Get user
- POST `/api/users` → Create user
- PUT `/api/users/{id}` → Update user
- DELETE `/api/users/{id}` → Delete user

DTOs: [UserDtos.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/dto/UserDtos.kt)

### Admin Endpoints
Controller: [AdminController.kt](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/src/main/kotlin/id/ten/ktarrowapi/controller/AdminController.kt)
- GET `/api/admin/secret` → ADMIN only
- GET `/api/admin/area` → ADMIN or MANAGER

## Example Requests

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"p@ss","email":"alice@example.com","roles":["USER"]}'
```

### Login
```bash
ACCESS=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"p@ss"}' | jq -r .data.accessToken)
echo "$ACCESS"
```

### Authorized request
```bash
curl http://localhost:8080/api/users \
  -H "Authorization: Bearer $ACCESS"
```

### Refresh token
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh_token_from_login>"}'
```

## Notes
- Initial package name was normalized; see [HELP.md](file:///Users/tetennugraha/Documents/RND/SPRING/kt-arrow-api/HELP.md).
- For production: use strong secrets, configure SSL, and proper migrations.

