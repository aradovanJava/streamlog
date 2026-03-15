# StreamLog

Aplikacija za praćenje sadržaja (anime, serije, filmovi, igre) izgrađena kao Spring Boot 4 projekt s MVC sučeljem i REST API-jem.

## Tehnologije

| Komponenta | Verzija |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.3 |
| Spring MVC / Spring Security | 7.x |
| Thymeleaf | 3.x |
| Spring Data JPA / Hibernate | 7.x |
| H2 (in-memory) | runtime |
| Auth0 Java JWT | 4.4.0 |
| springdoc-openapi | 3.0.0 |

## Pokretanje u IntelliJ IDEA

1. **Otvoriti projekt:** `File → Open` → odabrati mapu `streamlog`
2. **SDK:** `File → Project Structure → SDK` → postaviti na **Java 25**
3. **Maven:** IntelliJ će automatski preuzeti ovisnosti; ako ne, pokrenuti **Reload Maven Project**
4. **Pokrenuti:** `StreamlogApplication.java` → desni klik → *Run*
5. **Pristupiti:** [http://localhost:8080](http://localhost:8080)

## Zadana korisnička računa (in-memory H2)

| Korisnik | Lozinka | Uloga |
|---|---|---|
| `admin` | `admin123` | ADMIN — puno upravljanje |
| `user` | `user123` | USER — samo pregled i pretraživanje |

## MVC sučelje

| URL | Opis | Pristup |
|---|---|---|
| `/` | Redirect na `/content` | — |
| `/auth/login` | Prijavna forma | Javno |
| `/auth/register` | Registracijska forma | Javno |
| `/content` | Pregled i pretraživanje | USER + ADMIN |
| `/content/{id}` | Detalji unosa | USER + ADMIN |
| `/content/new` | Forma za novi unos | ADMIN |
| `/content/edit/{id}` | Forma za uređivanje | ADMIN |
| `/content/delete/{id}` | Brisanje (POST) | ADMIN |

## REST API

Baza URL-a: `/api`

### Autentifikacija

| Metoda | URL | Opis |
|---|---|---|
| `POST` | `/api/auth/login` | Prijava — vraća access + refresh token |
| `POST` | `/api/auth/register` | Registracija novog korisnika |
| `POST` | `/api/auth/refresh` | Obnova access tokena |
| `POST` | `/api/auth/logout` | Opoziv refresh tokena |

### Sadržaj (zahtijeva Bearer token)

| Metoda | URL | Opis | Uloga |
|---|---|---|---|
| `GET` | `/api/content` | Svi unosi | USER + ADMIN |
| `GET` | `/api/content/{id}` | Jedan unos | USER + ADMIN |
| `GET` | `/api/content/search` | Pretraživanje (`query`, `type`, `status`, `genre`) | USER + ADMIN |
| `POST` | `/api/content` | Novi unos | ADMIN |
| `PUT` | `/api/content/{id}` | Ažuriranje unosa | ADMIN |
| `DELETE` | `/api/content/{id}` | Brisanje unosa | ADMIN |

### Primjer: prijava i korištenje API-ja

```bash
# Prijava
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Dohvat sadržaja s access tokenom
curl http://localhost:8080/api/content \
  -H "Authorization: Bearer <access_token>"
```

## Swagger UI

Dostupan na: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

1. Pozvati `POST /api/auth/login` s `admin` / `admin123`
2. Kopirati `accessToken` iz odgovora
3. Kliknuti **Authorize** (gornji desni kut) → upisati token
4. Koristiti sve zaštićene endpointe

## H2 konzola

URL: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

| Polje | Vrijednost |
|---|---|
| JDBC URL | `jdbc:h2:mem:streamlogdb` |
| Username | `sa` |
| Password | *(prazno)* |

## Struktura projekta

```
src/main/java/hr/algebra/streamlog/
├── StreamlogApplication.java
├── config/
│   ├── DataInitializer.java      # Demo podaci
│   ├── OpenApiConfig.java        # Swagger / OpenAPI konfiguracija
│   └── SecurityConfig.java       # Dva filter chaina (API + MVC)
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
│   └── User.java                  # Implementira UserDetails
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
