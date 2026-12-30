# Assignment 1 – Secure RESTful Library Service

Spring Boot 4.1.2 · Java 17 · Spring Data JPA (H2) · Spring Security · springdoc-openapi (Swagger UI)

The midterm Library application was extended with a JSON REST API, database-backed authentication, centralized exception handling and Swagger documentation. The existing Thymeleaf pages from the midterm were left unchanged.

## How to run

```
.\mvnw.cmd spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Default user (created on first start): `admin` / `admin123`

## 1. REST API Web Service

New `@RestController` classes expose the domain models as JSON with full CRUD:

| Resource | Endpoints |
|---|---|
| Books | `GET /api/books`, `GET /api/books/{id}`, `POST /api/books`, `PUT /api/books/{id}`, `DELETE /api/books/{id}` |
| Authors | `GET /api/authors`, `GET /api/authors/{id}`, `POST /api/authors`, `PUT /api/authors/{id}`, `DELETE /api/authors/{id}` |
| Categories | `GET /api/categories`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `DELETE /api/categories/{id}` |

Classes: `BookRestController`, `AuthorRestController`, `CategoryRestController`.
`@JsonIgnore` on `Author.books` and `Category.books` prevents infinite JSON recursion.

Create author (201): 
![Create author](screenshots/04-post-author-201.png)

Create category (201): 
![Create category](screenshots/05-post-category-201.png)

Create book with author and category (201): 
![Create book](screenshots/06-post-book-201.png)

Update book (200): 
![Update book](screenshots/07-put-book-200.png)

Delete book (204): 
![Delete book](screenshots/08-delete-book-204.png)

List books (200, public): 
![List books](screenshots/02-get-books-200.png)

## 2. Spring Security & Authentication

`SecurityConfig` (`com.example.library.security`):

- CSRF disabled (`csrf.disable()`), HTTP Basic authentication (`Customizer.withDefaults()`), logout with `Customizer.withDefaults()`.
- Public: all `GET` requests, Swagger UI (`/swagger-ui.html`, `/swagger-ui/**`, `/v3/api-docs/**`) and the H2 console.
- Protected: every write operation (`POST`, `PUT`, `DELETE`) requires authentication.
- `CustomUserDetailsService` implements `UserDetailsService` and loads users from the `app_users` table (`AppUser` entity, `UserRepository`).
- Passwords are hashed with `BCryptPasswordEncoder`.
- `DataInitializer` creates the `admin` user on first start.

Write request without login is rejected (401): 
![401](screenshots/03-post-author-401-no-login.png)

## 3. Centralized Exception Handling

`GlobalExceptionHandler` (`@RestControllerAdvice`, applied to REST controllers) returns an `ApiError` JSON body with `timestamp`, `status`, `error`, `message`, `path` and `details`.

| Case | Status |
|---|---|
| Non-existent id (`ResourceNotFoundException`) | 404 |
| Validation errors (`MethodArgumentNotValidException`) | 400 |
| Malformed JSON, wrong parameter type | 400 |
| Duplicate ISBN / email / category name, deleting an author or category that is in use (`ConflictException`) | 409 |

Not found (404): 
![404](screenshots/09-get-book-404.png)

Validation error (400): 
![400](screenshots/10-post-author-400-validation.png)

Author still has books (409): 
![409 delete](screenshots/11-delete-author-409.png)

Duplicate email (409): 
![409 duplicate](screenshots/12-duplicate-email-409.png)

## 4. Swagger (OpenAPI) Documentation

`springdoc-openapi-starter-webmvc-ui` generates the interactive documentation automatically. `OpenApiConfig` adds an **Authorize** button (HTTP Basic), so protected endpoints can be tested directly from the UI. Controller methods are described with `@Operation` and `@Tag`.

![Swagger UI](screenshots/01-swagger-ui.png)

## Notes

- Because write operations now require authentication, the old Thymeleaf form actions (`POST /books/save`, etc.) also ask for the login. Viewing pages still works without login.
- To create a book via JSON, send the author and categories by id: `"author": {"id": 1}, "categories": [{"id": 1}]`.
