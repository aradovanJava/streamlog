# StreamLog

A content tracking application for anime, series, movies and games — built as a Spring Boot 4 project with an MVC interface and a REST API.

## Technologies

| Component | Version |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.3 |
| Spring MVC / Spring Security | 7.x |
| Thymeleaf | 3.x |
| Spring Data JPA / Hibernate | 7.x |
| H2 (in-memory) | runtime |
| Auth0 Java JWT | 4.4.0 |
| springdoc-openapi | 3.0.0 |

## Running the Project in IntelliJ IDEA

1. **Open the project:** `File → Open` → select the `streamlog` folder
2. **SDK:** `File → Project Structure → SDK` → set to **Java 25**
3. **Maven:** IntelliJ will automatically download dependencies; if not, run **Reload Maven Project**
4. **Run:** `StreamlogApplication.java` → right-click → *Run*
5. **Access:** [http://localhost:8080](http://localhost:8080)

## Default User Accounts (in-memory H2)

| Username | Password | Role |
|---|---|---|
| `admin` | `admin123` | ADMIN — full management |
| `user` | `user123` | USER — read and search only |

## MVC Interface

| URL | Description | Access |
|---|---|---|
| `/` | Redirect to `/content` | — |
| `/auth/login` | Login form | Public |
| `/auth/register` | Registration form | Public |
| `/content` | Browse and search | USER + ADMIN |
| `/content/{id}` | Entry details | USER + ADMIN |
| `/content/new` | New entry form | ADMIN |
| `/content/edit/{id}` | Edit entry form | ADMIN |
| `/content/delete/{id}` | Delete entry (POST) | ADMIN |

## REST API

Base URL: `/api`

### Authentication

| Method | URL | Description |
|---|---|---|
| `POST` | `/api/auth/login` | Login — returns access + refresh token |
| `POST` | `/api/auth/register` | Register a new user account |
| `POST` | `/api/auth/refresh` | Obtain a new access token |
| `POST` | `/api/auth/logout` | Revoke the refresh token |

### Content (requires Bearer token)

| Method | URL | Description | Role |
|---|---|---|---|
| `GET` | `/api/content` | All entries | USER + ADMIN |
| `GET` | `/api/content/{id}` | Single entry | USER + ADMIN |
| `GET` | `/api/content/search` | Search (`query`, `type`, `status`, `genre`) | USER + ADMIN |
| `POST` | `/api/content` | Create new entry | ADMIN |
| `PUT` | `/api/content/{id}` | Update entry | ADMIN |
| `DELETE` | `/api/content/{id}` | Delete entry | ADMIN |

### Example: Login and API Usage

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Fetch content using the access token
curl http://localhost:8080/api/content \
  -H "Authorization: Bearer <access_token>"
```

## Swagger UI

Available at: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

1. Call `POST /api/auth/login` with `admin` / `admin123`
2. Copy the `accessToken` from the response
3. Click **Authorize** (top right) → paste the token
4. Use any of the secured endpoints

## H2 Console

URL: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

| Field | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:streamlogdb` |
| Username | `sa` |
| Password | *(leave blank)* |

## Project Structure

```
src/main/java/hr/algebra/streamlog/
├── StreamlogApplication.java
├── config/
│   ├── DataInitializer.java      # Sample data on startup
│   ├── OpenApiConfig.java        # Swagger / OpenAPI configuration
│   └── SecurityConfig.java       # Two filter chains (API + MVC)
├── controller/
│   ├── mvc/
│   │   ├── AuthMvcController.java
│   │   ├── ContentMvcController.java
│   │   └── HomeController.java
│   └── rest/
│       ├── AuthRestController.java
│       └── ContentRestController.java
├── dto/
│   ├── ContentItemDto.java        # Java record
│   └── Dto.java                   # Login/Register/Token records
├── entity/
│   ├── ContentItem.java
│   ├── RefreshToken.java
│   └── User.java                  # Implements UserDetails
├── enums/
│   ├── ContentStatus.java
│   ├── ContentType.java
│   └── Role.java
├── repository/
│   ├── ContentItemRepository.java
│   ├── RefreshTokenRepository.java
│   └── UserRepository.java
├── security/
│   ├── JwtAuthFilter.java
│   ├── JwtService.java
│   └── UserDetailsServiceImpl.java
└── service/
    ├── AuthService.java
    ├── ContentService.java
    └── RefreshTokenService.java
```
