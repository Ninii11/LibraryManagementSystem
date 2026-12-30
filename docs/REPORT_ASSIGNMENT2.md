# Assignment 2 – Logging and Localization (i18n)

Extension of the Assignment 1 REST service (CRUD, Security, Exception Handling, Swagger). No new dependencies were needed: Spring Boot's built-in Logback and `MessageSource` are used.

## 1. Logging

**Configuration:** `src/main/resources/logback-spring.xml`

| Item | Setting |
|---|---|
| Console appender | pattern `%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level [%thread] %logger{36} - %msg%n` |
| File appender | `logs/library.log` |
| Rolling policy | `SizeAndTimeBasedRollingPolicy`: new file daily or at 10 MB, archives in `logs/archive/*.log.gz` (created automatically on rollover), 30 days history, 500 MB cap |
| Separate error log | `logs/library-error.log` (`ThresholdFilter`, ERROR only), 90 days history |
| Profile `dev` (default, `spring.profiles.active=dev`) | root INFO, `com.example.library` DEBUG, console + both files |
| Profile `prod` (`--spring.profiles.active=prod`) | root WARN, `com.example.library` INFO, `show-sql=false` (`application-prod.properties`) |

The log directory can be changed with `-DLOG_DIR=...`. `logs/` is listed in `.gitignore`.

**What is logged:**

| Flow | Classes | Entries |
|---|---|---|
| CRUD | `AuthorRestController`, `BookRestController`, `CategoryRestController` | INFO for create / update / delete with user name and entity id (books also ISBN); DEBUG for reads |
| Security | `SecurityEventLogger`, `RestAuthenticationEntryPoint`, `DataInitializer` | WARN for failed login (user name and reason) and for unauthorized requests (method, path, IP); DEBUG for successful login; INFO when the default user is created |
| Exceptions | `GlobalExceptionHandler` | WARN for 400 / 404 / 409 (method, path, English message; for validation only the names of the invalid fields); ERROR with stack trace for unexpected 500 errors |

The application's own log statements never write passwords, tokens, request bodies or submitted values. Stack traces of unexpected errors may contain technical details from the database driver.

### Console output (dev profile)

![Console output](screenshots/a2-01-console-logs.png)

### `logs/library.log`

Entries from a test run (CRUD, security and exception flows):

```
02:30:06.854 INFO  c.e.l.c.AuthorRestController - User 'admin' created author id=34
02:30:23.768 WARN  c.e.l.e.GlobalExceptionHandler - Not found on POST /api/books: Author not found: 2
02:30:56.737 INFO  c.e.l.c.BookRestController - User 'admin' created book id=33 isbn=978-0441013594
02:31:16.996 WARN  c.e.l.e.GlobalExceptionHandler - Conflict on DELETE /api/authors/34: Cannot delete author. This author has books assigned to them.
02:32:25.370 WARN  c.e.l.s.RestAuthenticationEntryPoint - Unauthorized request DELETE /api/authors/34 from 0:0:0:0:0:0:0:1 (InsufficientAuthenticationException)
```

![library.log](screenshots/a2-14-library-log.png)

Application start with the active profile:

![Startup log](screenshots/a2-14b-startup-log.png)

### `logs/library-error.log` (separate error log)

Only ERROR entries are written here. A request with a name longer than the database column (`POST /api/authors`) produces an HTTP 500 response and an ERROR entry with the stack trace:

![500 response](screenshots/a2-17-server-error-500.png)

![library-error.log](screenshots/a2-15-error-log.png)

### Log folder

The archive folder `logs/archive/` is created automatically when a log file rolls over (daily or at 10 MB).

![logs folder](screenshots/a2-13-logs-folder.png)

## 2. Localization (i18n)

- **Languages:** Georgian (`ka`, primary and default) and English (`en`).
- **Files:** `messages_ka.properties` (Georgian), `messages.properties` (English; default bundle and fallback for missing keys).
- **Locale resolution:** `I18nConfig` registers an `AcceptHeaderLocaleResolver` (supported `ka`, `en`; default `ka`). The language is taken from the `Accept-Language` header; unsupported languages fall back to Georgian. In Swagger UI every operation has an `Accept-Language` dropdown (`ka` / `en`).
- **Validation messages:** entity constraints use message keys such as `{author.name.required}`; `I18nConfig` connects Bean Validation to the `MessageSource`.
- **Error responses and status texts:** `GlobalExceptionHandler` and `RestAuthenticationEntryPoint` translate the `message` and the `error` (HTTP status) text. Exceptions carry a message key (`ResourceNotFoundException`, `ConflictException`, `BadRequestException`).
- **Settings:** `spring.messages.basename=messages`, `spring.messages.encoding=UTF-8`, `spring.messages.fallback-to-system-locale=false`.

![Swagger Accept-Language dropdown](screenshots/a2-02-swagger-accept-language.png)

### Not found (404) – `GET /api/books/999`

Georgian (`ka`):

![404 ka](screenshots/a2-03-404-ka.png)

English (`en`):

![404 en](screenshots/a2-04-404-en.png)

### Validation errors (400) – `POST /api/authors` with `{"name":"","email":"bad"}`

Georgian:

![400 ka](screenshots/a2-05-validation-400-ka.png)

English:

![400 en](screenshots/a2-06-validation-400-en.png)

### Conflicts (409)

Duplicate email, Georgian:

![409 ka](screenshots/a2-07-duplicate-409-ka.png)

Duplicate email, English:

![409 en](screenshots/a2-08-duplicate-409-en.png)

Deleting an author that still has books:

![409 delete](screenshots/a2-09-delete-author-409-ka.png)

### Unauthorized (401)

Georgian:

![401 ka](screenshots/a2-10-unauthorized-401-ka.png)

English:

![401 en](screenshots/a2-11-unauthorized-401-en.png)

### Successful create (201)

![201](screenshots/a2-12-create-201.png)

## Summary of tests

| Test | Result |
|---|---|
| `GET /api/books/999` (`ka`, `en`) | 404, localized message |
| Invalid author body (`ka`, `en`) | 400, localized validation messages |
| Duplicate author email (`ka`, `en`) | 409, localized message |
| Delete author with books | 409, localized message |
| Write request without login (`ka`, `en`) | 401, localized message |
| Create author / book | 201, INFO entry in `library.log` |
| Too long value (database error) | 500, ERROR entry in `library-error.log` |