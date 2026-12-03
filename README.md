# Fundoo Notes Backend

> **A modular, event-driven, production-oriented note-management backend built with Java 21, Spring Boot 4.1.2, MySQL, Redis, Apache ActiveMQ, RabbitMQ, Spring Batch, Apache POI, and Spring AOP.**

---

## Table of Contents

- [A. Project Introduction](#a-project-introduction)
- [B. Problem Statement](#b-problem-statement)
- [C. Project Objectives](#c-project-objectives)
- [D. Key Features](#d-key-features)
- [E. Technology Stack](#e-technology-stack)
- [F. System Architecture](#f-system-architecture)
- [G. Complete Folder Structure](#g-complete-folder-structure)
- [H. Implementation Details](#h-implementation-details)
- [I. Application Workflow](#i-application-workflow)
- [J. Installation and Setup](#j-installation-and-setup)
- [K. Running the Application](#k-running-the-application)
- [L. API Documentation](#l-api-documentation)
- [M. Testing](#m-testing)
- [N. Demonstrations and Verification](#n-demonstrations-and-verification)
- [O. Future Enhancements](#o-future-enhancements)
- [P. Author Information & Attribution](#p-author-information--attribution)

---

## A. Project Introduction

### What Is Fundoo Notes Backend?

**Fundoo Notes Backend** is a RESTful backend service that powers a personal digital note-taking and reminder platform (inspired by tools like Google Keep). It allows users to securely register accounts, log in, create and organize notes (pinning important notes, archiving older notes, or moving unwanted notes to trash), schedule note reminders, verify one-time passcodes (OTPs), and bulk-import notes from Excel spreadsheets.

### What Problem Does It Solve?

Modern productivity applications need much more than simple database CRUD (Create, Read, Update, Delete) operations. A dependable note-management platform must:
- Protect user accounts and ensure one user can never read or alter another user's private notes.
- Offload slow tasks (such as sending emails or processing registration workflows) so users receive instant API responses.
- Keep repeated reads fast through caching while ensuring cached data stays accurate after updates.
- Handle bulk data imports safely without crashing or corrupting partial records.
- Provide clear audit trails and performance visibility without cluttering business logic.

### Real-World Relevance

This project demonstrates how real-world enterprise backend systems combine **synchronous REST APIs**, **relational persistence**, **in-memory caching**, **asynchronous message brokers**, **batch pipelines**, and **aspect-oriented observability** into one cohesive, maintainable codebase.

---

## B. Problem Statement

For everyday users and organizations managing large collections of personal or work notes, basic note tools quickly run into practical limitations:

1. **Privacy & Data Isolation Risks:** Without strict token verification and ownership checks, APIs risk exposing private notes to unauthorized callers.
2. **Slow User Experience Under Heavy Workloads:** Sending notification emails or logging onboarding events directly inside an HTTP request forces users to wait for external mail servers or downstream tasks to finish before getting a response.
3. **Database Bottlenecks on Repeated Reads:** Fetching a user's note list repeatedly from disk-backed relational storage adds unnecessary latency and database load.
4. **Manual Data Entry Friction:** Users migrating notes from spreadsheets have no automated, validated way to upload dozens or hundreds of notes at once.
5. **Fragile Error Reporting & Difficult Debugging:** Without centralized exception handling and cross-cutting logging, clients receive inconsistent error messages and developers struggle to trace slow endpoints.

**Fundoo Notes Backend** addresses every one of these gaps by pairing stateless JWT authentication and BCrypt credential hashing with Spring Cache, Redis, ActiveMQ, RabbitMQ, Spring Batch + Apache POI, `@RestControllerAdvice` error handling, and Spring AOP monitoring.

---

## C. Project Objectives

- **Secure Identity & Access Control:** Hash user passwords with BCrypt and issue signed HMAC-SHA256 JSON Web Tokens (JWT) for stateless request authentication.
- **Complete Note Lifecycle Management:** Support creating, listing, pinning/unpinning, archiving/unarchiving, and trashing/restoring notes with strict owner-only access checks.
- **Asynchronous Event-Driven Messaging:** Decouple user registration notifications (via Apache ActiveMQ / JMS) and scheduled note reminder emails (via RabbitMQ / AMQP) from HTTP request threads.
- **Fast Caching & Ephemeral OTP Storage:** Use Redis for TTL-bound key-value storage and single-use 6-digit OTP verification, alongside Spring Cache for note-list reads.
- **Bulk Data Ingestion:** Import `.xlsx` spreadsheets reliably using chunk-oriented Spring Batch jobs and Apache POI.
- **Centralized Observability & Clean Architecture:** Capture method entry/exit logs and execution latency via Spring AOP, standardize all HTTP error payloads via `GlobalExceptionHandler`, and keep secrets externalized via environment variables.

---

## D. Key Features

| Feature | What It Does | How It Works | Why It Is Important |
|---|---|---|---|
| **User Registration & Login** | Creates user accounts and authenticates returning users. | `UserServiceImpl` checks email uniqueness, hashes passwords with BCrypt (`PasswordService`), saves `User` to MySQL, publishes a `UserRegistrationEvent`, and issues signed JWTs (`JwtTokenService`). | Protects stored credentials even if database records are compromised and enables stateless API authentication. |
| **Note Lifecycle Management** | Creates notes, lists user notes, and toggles `pinned`, `archived`, and `trashed` flags. | `NoteServiceImpl` validates the caller's JWT, verifies note ownership against `NoteRepository`, and delegates state mutations through a unified helper. | Prevents cross-user data leaks while giving users full organizational control over their notes. |
| **Application-Level Caching** | Speeds up repeated `GET /api/notes` requests per user. | `@Cacheable("notes")` caches note lists keyed by resolved user ID; `@CacheEvict(value = "notes", allEntries = true)` invalidates stale entries whenever notes are created or modified. | Reduces redundant database queries while keeping read responses consistent with mutations. |
| **Asynchronous JMS Onboarding** | Emits user registration events without slowing down sign-up responses. | `JmsUserRegistrationEventPublisher` serializes `UserRegistrationEvent` to JSON and pushes it to `user.registration.queue` on ActiveMQ; `UserRegistrationEventConsumer` listens and processes it asynchronously. | Decouples registration persistence from downstream onboarding notifications. |
| **RabbitMQ Reminder Pipeline & Email Delivery** | Schedules note reminders and sends formatted notification emails. | `ReminderController` validates note ownership and publishes `ReminderEvent` via `RabbitMQReminderProducer` to a direct exchange; `RabbitMQReminderConsumer` consumes the message and triggers `EmailServiceImpl` over Gmail SMTP. | Keeps reminder API responses fast (`202 Accepted`) and resilient against SMTP latency. |
| **Redis Key-Value Store & OTP Verification** | Stores temporary keys and issues/verifies single-use 6-digit OTPs via email. | `OtpServiceImpl` generates a cryptographically random 6-digit code with `SecureRandom`, stores it in Redis under `OTP:<email>` with a 300-second TTL, dispatches it via `EmailService`, and deletes it upon verification. | Enforces short-lived, single-use verification codes without cluttering relational tables. |
| **Spring Batch & Excel Bulk Import** | Executes background chunk jobs and imports notes from `.xlsx` spreadsheets. | `ExcelImportController` validates `.xlsx` uploads and launches `excelNoteImportJob`; `ExcelNoteImportConfig` streams rows via Apache POI (`WorkbookFactory`), validates titles, and writes chunks of 20 notes to MySQL. | Enables reliable bulk onboarding of notes with automatic row validation and Spring Batch job tracking. |
| **Global Exception Handling** | Converts validation, auth, and domain errors into uniform JSON payloads. | `GlobalExceptionHandler` (`@RestControllerAdvice`) maps `DuplicateEmailException` (`409`), `InvalidCredentialsException` (`401`), `NoteNotFoundException` (`404`), `IllegalArgumentException` / `@Valid` errors (`400`), and unexpected errors (`500`) into `ApiErrorResponseDto`. | Gives frontend and API consumers predictable, structured error responses across every endpoint. |
| **Spring AOP Logging & Metrics** | Logs service execution flow and method latency automatically. | `LoggingAspect` (`@Before`/`@After`) logs method entry and completion; `PerformanceAspect` (`@Around`) measures execution duration in milliseconds for `com.fundoo.notes.service..*(..)`. | Delivers uniform operational telemetry without polluting business logic with boilerplate timing code. |
| **Global CORS Support** | Allows browser-based frontends to call backend endpoints safely. | `WebConfig` configures `CorsRegistry` with environment-configurable allowed origins (`http://localhost:5173`, `http://127.0.0.1:5173`, `http://localhost:3000`). | Enables seamless integration with React/Vite or other SPA frontends. |

---

## E. Technology Stack

| Category | Technology | Purpose in This Project |
|---|---|---|
| **Programming Language** | Java 21 (LTS) | Primary backend language providing modern records (`NoteExcelRow`, `ReminderEvent`, `UserRegistrationEvent`), strong typing, and LTS stability. |
| **Frameworks** | Spring Boot 4.1.2 (Web MVC, Data JPA, Validation, Cache, Batch, AMQP, ActiveMQ, Redis, Mail, AOP, Actuator) | Auto-configuration, embedded Tomcat server, dependency injection, REST routing, ORM, messaging abstractions, batch orchestration, and health endpoints. |
| **Libraries** | `jjwt` 0.13.0 (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) | Creates and verifies HMAC-SHA256 signed JSON Web Tokens. |
| **Libraries** | Spring Security Crypto (`BCryptPasswordEncoder`) | One-way salted password hashing and verification without pulling in heavy filter-chain boilerplate. |
| **Libraries** | Apache POI (`poi-ooxml` 5.4.1) | Parses `.xlsx` Excel workbooks row by row during batch note imports. |
| **Libraries** | Jackson Databind & Jakarta Validation | JSON serialization/deserialization for REST/JMS payloads and declarative `@NotBlank`, `@Email`, `@Future`, `@NotNull` DTO validation. |
| **Databases & Caches** | MySQL 8 (`mysql-connector-j`) | Primary relational database storing `users`, `notes`, and Spring Batch metadata tables. |
| **Databases & Caches** | H2 Database (Test Scope 2.4.240) | In-memory database running in `MODE=MySQL` for self-contained repository and context integration tests. |
| **Databases & Caches** | Redis (`spring-boot-starter-data-redis`) | High-speed key-value store for temporary entries and TTL-managed OTP codes. |
| **Message Brokers** | Apache ActiveMQ (JMS) & RabbitMQ (AMQP) | Asynchronous queue/exchange brokers decoupling user registration events and note reminder notifications. |
| **Build & Dev Tools** | Apache Maven 3.10.0 (`mvnw` / `mvnw.cmd`), Spring Boot DevTools, PowerShell (`start_services.ps1`), Postman (`fundoo_notes_postman_collection.json`) | Reproducible dependency resolution, compilation, testing, packaging, local service orchestration, and API collection testing. |

---

## F. System Architecture

The application uses a **clean layered architecture** combined with **event-driven asynchronous pipelines** and **cross-cutting AOP instrumentation**.

```mermaid
flowchart TB
    Client["Client / React Frontend / Postman"] -->|"HTTP / REST + JWT"| Controllers["REST Controllers\n(User, Note, Reminder, Redis, Batch, ExcelImport)"]
    Controllers -->|"@Valid DTOs"| Validation["Jakarta Validation\n& GlobalExceptionHandler"]
    Controllers -->|"Invokes"| Services["Service Layer\n(User, Note, Token, Password, Otp, Redis, Email)"]

    AOP["Spring AOP\n(LoggingAspect & PerformanceAspect)"] -.->|"Intercepts com.fundoo.notes.service..*"| Services

    Services -->|"JPA / Hibernate"| Repos["Repository Layer\n(UserRepository, NoteRepository)"]
    Repos -->|"JDBC"| MySQL[("MySQL 8\n(users, notes, batch_*)" )]

    Services -->|"@Cacheable / @CacheEvict"| Cache["Spring Cache\n(Simple In-Memory)"]
    Services -->|"RedisTemplate"| Redis[("Redis\n(Key-Value & OTP TTL)")]

    Services -->|"JmsTemplate"| ActiveMQ[["Apache ActiveMQ\n(user.registration.queue)"]]
    ActiveMQ -->|"@JmsListener"| JmsConsumer["UserRegistrationEventConsumer"]

    Controllers -->|"RabbitTemplate"| RabbitMQ[["RabbitMQ\n(fundoo.reminder.exchange -> queue)"]]
    RabbitMQ -->|"@RabbitListener"| RabbitConsumer["RabbitMQReminderConsumer"]
    RabbitConsumer -->|"dispatchReminderEmail"| Mail["EmailServiceImpl\n(Gmail SMTP)"]
    Controllers -->|"dispatchOtpEmail"| Mail

    Controllers -->|"JobLauncher"| Batch["Spring Batch\n(noteProcessingJob / excelNoteImportJob)"]
    Batch -->|"Apache POI"| Excel[".xlsx Workbook"]
    Batch -->|"Chunk Write"| Repos
```

### Architectural Decisions & Module Responsibilities

- **Branch Separation (`main` vs `develop`):** Per repository workflow policy, `main` contains exclusively this `README.md` documentation, while the full application source code, `MIGRATION_NOTES.md`, `.env.example`, and Postman collection live on `develop` (built via 16 `feature/*` branches).
- **Controller Layer (`com.fundoo.notes.controller`):** Handles HTTP routing, request-body validation (`@Valid`), multipart file checks, and Bearer header parsing, keeping business rules out of controllers.
- **Service Layer (`com.fundoo.notes.service` & `impl`):** Encapsulates password hashing, JWT verification, note ownership validation, caching annotations, Redis OTP lifecycle, SMTP dispatch, and event publishing behind clean interfaces.
- **Repository & Entity Layer (`com.fundoo.notes.entity` & `repository`):** Maps `User` (1) $\rightarrow$ `Note` (N) via lazy `@ManyToOne` foreign key `user_id` and provides derived Spring Data queries.
- **Configuration & Aspect Layer (`com.fundoo.notes.config` & `aspect`):** Isolates infrastructure wiring (BCrypt, JMS, RabbitMQ, Redis, Cache, Batch, Excel Batch, Jackson, CORS) and cross-cutting logging/latency measurement.

---

## G. Complete Folder Structure

> **Note:** `main` holds only `README.md`. The full codebase directory tree below reflects the `develop` branch of this repository:

```text
Fundoo_Notes_Backend/
├── .env.example                                              # Template documenting all required environment variables
├── .gitattributes                                            # Line-ending normalization rules for Maven wrapper scripts
├── .gitignore                                                # Excludes build artifacts, IDE files, and .env* secrets
├── MIGRATION_NOTES.md                                        # Detailed log of refactoring, bug fixes, and attribution
├── fundoo_notes_postman_collection.json                      # Ready-to-import Postman collection for all API endpoints
├── mvnw                                                      # Unix Maven Wrapper script
├── mvnw.cmd                                                  # Windows Maven Wrapper script
├── pom.xml                                                   # Maven dependencies, Java 21 config, and Spring Boot plugin
├── start_services.ps1                                        # PowerShell helper loading .env and starting local services
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties                          # Maven 3.10.0 distribution coordinates
└── src/
    ├── main/
    │   ├── java/com/fundoo/notes/
    │   │   ├── FundooNotesApplication.java                   # Spring Boot main application entrypoint
    │   │   ├── aspect/
    │   │   │   ├── LoggingAspect.java                        # @Before / @After service method logging
    │   │   │   └── PerformanceAspect.java                    # @Around service execution-time tracking
    │   │   ├── config/
    │   │   │   ├── BatchConfig.java                          # Chunk-based sample noteProcessingJob config
    │   │   │   ├── CacheConfig.java                          # Enables @EnableCaching support
    │   │   │   ├── ExcelNoteImportConfig.java                # Apache POI reader + Spring Batch excelNoteImportJob
    │   │   │   ├── JmsConfig.java                            # Enables @EnableJms listener support
    │   │   │   ├── ObjectMapperConfig.java                   # Configures shared Jackson ObjectMapper bean
    │   │   │   ├── PasswordConfig.java                       # Configures BCryptPasswordEncoder bean
    │   │   │   ├── RabbitMQConfig.java                       # Declares exchange, durable queue, binding, and JSON converter
    │   │   │   ├── RedisConfig.java                          # Configures String/JSON RedisTemplate serializers
    │   │   │   └── WebConfig.java                            # Global CORS configuration for frontend origins
    │   │   ├── controller/
    │   │   │   ├── BatchJobController.java                   # POST /api/batch/run endpoint
    │   │   │   ├── ExcelImportController.java                # POST /api/batch/import/notes (.xlsx upload)
    │   │   │   ├── NoteController.java                       # Note CRUD & pin/archive/trash endpoints
    │   │   │   ├── RedisController.java                      # Redis key-value and OTP generate/verify endpoints
    │   │   │   ├── ReminderController.java                   # POST /api/reminders RabbitMQ trigger
    │   │   │   └── UserController.java                       # POST /api/users/register and /login endpoints
    │   │   ├── dto/
    │   │   │   ├── request/
    │   │   │   │   ├── LoginRequestDto.java                  # Validated login email/password payload
    │   │   │   │   ├── NoteExcelRow.java                     # Record holding one parsed Excel title/description row
    │   │   │   │   ├── NoteRequestDto.java                   # Validated note creation payload
    │   │   │   │   ├── ReminderRequestDto.java               # Validated noteId + future reminderTime payload
    │   │   │   │   └── UserRegisterRequestDto.java           # Validated registration payload
    │   │   │   └── response/
    │   │   │       ├── ApiErrorResponseDto.java              # Standardized error payload (status, message, path, errors)
    │   │   │       ├── LoginResponseDto.java                 # JWT token + login status response
    │   │   │       ├── NoteResponseDto.java                  # Safe note projection with lifecycle flags
    │   │   │       └── UserResponseDto.java                  # Safe user projection omitting password
    │   │   ├── entity/
    │   │   │   ├── Note.java                                 # JPA entity mapped to `notes` table
    │   │   │   └── User.java                                 # JPA entity mapped to `users` table
    │   │   ├── event/
    │   │   │   ├── ReminderEvent.java                        # Immutable RabbitMQ reminder event record
    │   │   │   └── UserRegistrationEvent.java                # Immutable ActiveMQ registration event record
    │   │   ├── exception/
    │   │   │   ├── DuplicateEmailException.java              # 409 Conflict exception for duplicate email
    │   │   │   ├── GlobalExceptionHandler.java               # Centralized @RestControllerAdvice exception mapper
    │   │   │   ├── InvalidCredentialsException.java          # 401 Unauthorized exception for auth/JWT failures
    │   │   │   └── NoteNotFoundException.java                # 404 Not Found exception for missing/unowned notes
    │   │   ├── repository/
    │   │   │   ├── NoteRepository.java                       # JPA repository with user, active, and title-search queries
    │   │   │   └── UserRepository.java                       # JPA repository with findByEmail lookup
    │   │   └── service/
    │   │       ├── EmailService.java                         # Contract for OTP & reminder email delivery
    │   │       ├── NoteService.java                          # Contract for note creation, retrieval & toggles
    │   │       ├── OtpService.java                           # Contract for 6-digit OTP generation & verification
    │   │       ├── PasswordService.java                      # Contract for BCrypt hashing & verification
    │   │       ├── RedisService.java                         # Contract for Redis CRUD and TTL operations
    │   │       ├── ReminderEventPublisher.java               # Contract for publishing reminder events
    │   │       ├── TokenService.java                         # Contract for JWT issuance & verification
    │   │       ├── UserRegistrationEventPublisher.java       # Contract for publishing user registration events
    │   │       ├── UserService.java                          # Contract for user registration & authentication
    │   │       └── impl/
    │   │           ├── EmailServiceImpl.java                 # JavaMailSender SMTP implementation
    │   │           ├── JmsUserRegistrationEventPublisher.java# ActiveMQ JSON event publisher
    │   │           ├── JwtTokenService.java                  # JJWT HMAC-SHA256 token provider
    │   │           ├── NoteServiceImpl.java                  # Cached & ownership-verified note service
    │   │           ├── OtpServiceImpl.java                   # SecureRandom + Redis TTL OTP implementation
    │   │           ├── PasswordServiceImpl.java              # BCryptPasswordEncoder delegate
    │   │           ├── RabbitMQReminderConsumer.java         # @RabbitListener triggering reminder emails
    │   │           ├── RabbitMQReminderProducer.java         # RabbitTemplate event publisher
    │   │           ├── RedisServiceImpl.java                 # RedisTemplate key-value implementation
    │   │           ├── UserRegistrationEventConsumer.java    # @JmsListener consuming registration events
    │   │           └── UserServiceImpl.java                  # Registration, login, and JMS event orchestration
    │   └── resources/
    │       └── application.properties                        # Externalized configuration for DB, JWT, brokers, Redis, SMTP
    └── test/
        └── java/com/fundoo/notes/
            ├── FundooNotesApplicationTests.java              # Full Spring context load verification (H2)
            ├── PasswordHashGeneratorTest.java                # BCrypt hash generation & verification check
            ├── controller/
            │   ├── NoteControllerTest.java                   # Mockito unit tests for NoteController
            │   └── UserControllerTest.java                   # Mockito unit tests for UserController
            ├── dto/
            │   ├── request/RequestDtoValidationTest.java     # Jakarta Bean Validation tests for request DTOs
            │   └── response/ResponseDtoTest.java             # Unit tests for UserResponseDto & LoginResponseDto
            ├── entity/
            │   ├── NoteTest.java                             # Unit tests for Note entity defaults & accessors
            │   └── UserTest.java                             # Unit tests for User entity constructors & accessors
            ├── exception/
            │   └── GlobalExceptionHandlerTest.java           # Unit tests for HTTP error mapping
            ├── repository/
            │   ├── NoteRepositoryTest.java                   # @DataJpaTest persistence & query tests (H2)
            │   └── UserRepositoryTest.java                   # @SpringBootTest repository tests (H2)
            └── service/impl/
                ├── JwtTokenServiceTest.java                  # Token issuance, validation, expiry & secret guard tests
                ├── NoteServiceImplTest.java                  # Note CRUD, toggle, ownership & JWT tests
                ├── PasswordServiceImplTest.java              # BCrypt hashing & salt uniqueness tests
                └── UserServiceImplTest.java                  # Registration, login & JMS publish tests
```

---

## H. Implementation Details

### 1. Security & Authentication (`JwtTokenService`, `PasswordServiceImpl`, `UserServiceImpl`)
- **Password Hashing:** `PasswordConfig` registers `BCryptPasswordEncoder`, wrapped by `PasswordServiceImpl.hashPassword(...)` and `verifyPassword(...)`. Plain-text passwords are never stored or returned in DTOs.
- **JWT Issuance & Guardrails:** `JwtTokenService` decodes the Base64 `app.jwt.secret` (`JWT_SECRET`) at startup and enforces a fail-fast `IllegalStateException` if blank. Tokens use the user's email as the JWT `sub` claim with a configurable 24-hour (`86400000` ms) expiration.
- **Token Normalization:** `NoteServiceImpl.resolveAuthenticatedUser(...)` accepts either `Bearer <token>` or raw token strings (matching `fundoo_notes_postman_collection.json`), validates the signature and expiry, and resolves the `User` entity from `UserRepository`.

### 2. Note Ownership & Caching (`NoteServiceImpl`, `CacheConfig`)
- **Unified Lifecycle State Toggler:** `toggleNotePinStatus`, `toggleNoteArchiveStatus`, and `toggleNoteTrashStatus` delegate to `updateNoteLifecycleState(...)`, which calls `findOwnedNote(...)` to verify both existence and `targetNote.getUser().getId().equals(authenticatedUser.getId())`. Unauthorized access throws `NoteNotFoundException` (`404`) rather than revealing resource existence.
- **Caching Strategy:** `fetchUserNotes` is annotated with `@Cacheable(value = "notes", key = "#root.target.resolveUserIdFromToken(#p0)")`. Mutations (`createNote`, `toggleNotePinStatus`, `toggleNoteArchiveStatus`, `toggleNoteTrashStatus`) carry `@CacheEvict(value = "notes", allEntries = true)` so subsequent reads reflect changes immediately.

### 3. Asynchronous Messaging & Email Integration
- **JMS / ActiveMQ:** `UserServiceImpl.registerUser(...)` persists the `User` and invokes `JmsUserRegistrationEventPublisher.publishRegistrationEvent(...)`, serializing `UserRegistrationEvent` with Jackson into `user.registration.queue`. `UserRegistrationEventConsumer` deserializes and logs incoming events.
- **RabbitMQ / AMQP & SMTP:** `RabbitMQConfig` declares a `DirectExchange` (`fundoo.reminder.exchange`), durable `Queue` (`fundoo.reminder.queue`), `Binding` (`reminder.created`), and `JacksonJsonMessageConverter`. `ReminderController` verifies the note belongs to the caller and sends `ReminderEvent` via `RabbitMQReminderProducer`. `RabbitMQReminderConsumer` delegates email delivery to `EmailServiceImpl.dispatchReminderEmail(...)`.

### 4. Redis OTP & Spring Batch Excel Import
- **Redis OTP:** `OtpServiceImpl` uses `java.security.SecureRandom` to generate 6-digit OTPs stored under `OTP:<email>` for 300 seconds (`app.redis.otp-expiration`). `RedisController` dispatches the code via `EmailServiceImpl.dispatchOtpEmail(...)` and omits the raw OTP from HTTP responses. On verification, `validateAndConsumeOtp(...)` removes the Redis key immediately to enforce single use.
- **Batch Processing:** `ExcelNoteImportConfig` configures `excelNoteImportJob` with `@StepScope` `excelNoteReader` (streaming `.xlsx` rows via Apache POI while skipping headers and empty rows and safely closing the `Workbook`), `excelNoteProcessor` (skipping blank titles or titles > 255 characters), and `excelNoteWriter` (saving chunks of 20 `Note` entities). `ExcelImportController` writes the uploaded file to a temporary `.xlsx` path and cleans it up in a `finally` block.

---

## I. Application Workflow

```mermaid
flowchart LR
    A["1. Register\nPOST /api/users/register"] --> B["BCrypt Hash\n& Save User to MySQL"]
    B --> C["ActiveMQ\nUserRegistrationEvent"]
    A --> D["2. Login\nPOST /api/users/login"]
    D --> E["Verify BCrypt\n& Issue JWT"]
    E --> F["3. Manage Notes\n/api/notes & /pin|archive|trash"]
    F --> G["Validate JWT + Ownership\nMySQL + Spring Cache"]
    E --> H["4. Schedule Reminder\nPOST /api/reminders"]
    H --> I["RabbitMQ Exchange\n-> Consumer -> Gmail SMTP"]
    E --> J["5. Bulk Import\nPOST /api/batch/import/notes"]
    J --> K["Spring Batch + Apache POI\n-> Chunk Save to MySQL"]
    L["6. OTP Flow\n/api/redis/otp/generate & verify"] --> M["Redis TTL Store\n+ Gmail SMTP"]
```

1. **Initialization:** Spring Boot initializes Hibernate JPA tables (`users`, `notes`), Spring Batch metadata tables (`spring.batch.jdbc.initialize-schema=always`), RedisTemplate, JMS/RabbitMQ listeners, and AOP proxies.
2. **Account Onboarding:** A client registers via `/api/users/register`; `UserServiceImpl` validates uniqueness, hashes the password, persists the account, and emits a JMS event.
3. **Authentication:** The client logs in via `/api/users/login` and receives a signed JWT.
4. **Protected Note & Import Workflows:** The client attaches the JWT in the `Authorization` header to create/list/toggle notes, schedule RabbitMQ reminders, or upload `.xlsx` files to `/api/batch/import/notes`.
5. **Observability & Error Handling:** Every service invocation is logged with execution time by `LoggingAspect` and `PerformanceAspect`, while any validation or domain failure is translated cleanly by `GlobalExceptionHandler`.

---

## J. Installation and Setup

### Prerequisites

- **Java Development Kit (JDK):** Java 21 or higher (`java -version`)
- **Build Tool:** Included Maven Wrapper (`.\mvnw.cmd` on Windows, `./mvnw` on Linux/macOS)
- **Database:** MySQL 8.x running on port `3306` with database `fundoo_notes`
- **Cache / OTP Store:** Redis running on port `6379`
- **Message Brokers:**
  - Apache ActiveMQ running on port `61616`
  - RabbitMQ running on port `5672`
- **SMTP (Optional for live email delivery):** Gmail account with an App Password

### Step 1: Clone the Repository

Notice that application source code is on the `develop` branch (while `main` contains documentation):

```bash
git clone -b develop https://github.com/Deepanwitha06/Fundoo_Notes_Backend.git
cd Fundoo_Notes_Backend
```

### Step 2: Create the MySQL Database

```sql
CREATE DATABASE IF NOT EXISTS fundoo_notes;
```

### Step 3: Start Supporting Services (Docker Quickstart)

If you use Docker for local infrastructure:

```bash
# Redis
docker run -d --name fundoo-redis -p 6379:6379 redis:7-alpine

# RabbitMQ (with Management UI on http://localhost:15672)
docker run -d --name fundoo-rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management

# Apache ActiveMQ Classic
docker run -d --name fundoo-activemq -p 61616:61616 -p 8161:8161 apache/activemq-classic:latest
```

### Step 4: Configure Environment Variables

Copy `.env.example` to `.env` and fill in your local values (never commit `.env`):

```powershell
Copy-Item .env.example .env
```

| Variable | Description | Example / Default |
|---|---|---|
| `SERVER_PORT` | HTTP server port | `8082` |
| `DB_URL` | MySQL JDBC URL | `jdbc:mysql://localhost:3306/fundoo_notes` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(required for MySQL)* |
| `JWT_SECRET` | Base64-encoded 256-bit+ HMAC secret | *(required; >= 32 bytes Base64)* |
| `ACTIVEMQ_BROKER_URL` | ActiveMQ TCP URL | `tcp://localhost:61616` |
| `ACTIVEMQ_USER` / `ACTIVEMQ_PASSWORD` | ActiveMQ credentials | `admin` / `admin` |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | RabbitMQ host and AMQP port | `localhost` / `5672` |
| `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | RabbitMQ credentials | `guest` / `guest` |
| `REDIS_HOST` / `REDIS_PORT` | Redis host and port | `localhost` / `6379` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | Gmail SMTP address and App Password | *(optional; required for email dispatch)* |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `http://localhost:5173,http://127.0.0.1:5173,http://localhost:3000` |

---

## K. Running the Application

### Option 1: Using Maven Wrapper (Recommended)

Ensure environment variables (`DB_PASSWORD`, `JWT_SECRET`, etc.) are exported in your shell, then build and run:

**Windows (PowerShell):**
```powershell
.\mvnw.cmd clean package -DskipTests
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="<your-base64-encoded-32-byte-secret>"
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**
```bash
./mvnw clean package -DskipTests
export DB_PASSWORD="your_mysql_password"
export JWT_SECRET="<your-base64-encoded-32-byte-secret>"
./mvnw spring-boot:run
```

### Option 2: Running the Packaged JAR or Helper Script

```powershell
java -jar target\fundoo-notes-0.0.1-SNAPSHOT.jar
```

On Windows, you can also review and run `.\start_services.ps1` (which automatically loads `.env` if present and checks MySQL, Redis, RabbitMQ, ActiveMQ, and the Spring Boot JAR).

Once started, the backend listens on **`http://localhost:8082`** (or your configured `SERVER_PORT`).

---

## L. API Documentation

Import [`fundoo_notes_postman_collection.json`](fundoo_notes_postman_collection.json) (on `develop`) directly into Postman for preconfigured requests and automatic `jwt_token` / `noteId` variable capture.

### 1. User Management (`/api/users`)

| Method | Endpoint | Auth | Request Body | Success Response |
|---|---|---|---|---|
| `POST` | `/api/users/register` | Public | `{"firstName":"Deepanwitha","email":"user@example.com","password":"Password@123"}` | `201 Created` -> `{"id":1,"firstName":"Deepanwitha","email":"user@example.com"}` |
| `POST` | `/api/users/login` | Public | `{"email":"user@example.com","password":"Password@123"}` | `200 OK` -> `{"token":"<jwt>","message":"Login successful"}` |

### 2. Notes Management (`/api/notes`)

> **Authentication:** Pass `Authorization: Bearer <jwt_token>` (raw `<jwt_token>` is also accepted on `/api/notes` endpoints).

| Method | Endpoint | Request Body / Params | Success Response |
|---|---|---|---|
| `POST` | `/api/notes` | `{"title":"My Fundoo Note","description":"Created from Postman"}` | `201 Created` -> `NoteResponseDto` |
| `GET` | `/api/notes` | *None* | `200 OK` -> `List<NoteResponseDto>` |
| `PATCH` | `/api/notes/{noteId}/pin` | Path: `noteId` | `200 OK` -> toggled `pinned` flag |
| `PATCH` | `/api/notes/{noteId}/archive` | Path: `noteId` | `200 OK` -> toggled `archived` flag |
| `PATCH` | `/api/notes/{noteId}/trash` | Path: `noteId` | `200 OK` -> toggled `trashed` flag |

Example `NoteResponseDto`:
```json
{
  "id": 1,
  "title": "My Fundoo Note",
  "description": "Created from Postman",
  "pinned": false,
  "archived": false,
  "trashed": false
}
```

### 3. Reminders via RabbitMQ (`/api/reminders`)

| Method | Endpoint | Auth | Request Body | Success Response |
|---|---|---|---|---|
| `POST` | `/api/reminders` | `Bearer <jwt>` | `{"noteId":1,"reminderTime":"2026-12-31T10:00:00"}` | `202 Accepted` -> `{"message":"Reminder event published successfully"}` |

### 4. Redis Key-Value & OTP (`/api/redis`)

| Method | Endpoint | Auth | Parameters | Success Response |
|---|---|---|---|---|
| `POST` | `/api/redis/save` | Public | `?key=sampleKey&value=sampleValue` | `200 OK` -> `{"message":"Data saved successfully"}` (10-min TTL) |
| `GET` | `/api/redis/get/{key}` | Public | Path: `key` | `200 OK` -> `{"key":"sampleKey","value":"sampleValue"}` or `404 Not Found` |
| `DELETE` | `/api/redis/delete/{key}` | Public | Path: `key` | `200 OK` -> `{"message":"Data deleted successfully"}` |
| `POST` | `/api/redis/otp/generate` | Public | `?email=user@example.com` | `200 OK` -> `{"message":"OTP sent successfully to registered email","email":"user@example.com"}` |
| `POST` | `/api/redis/otp/verify` | Public | `?email=user@example.com&otp=123456` | `200 OK` -> `{"message":"OTP verified successfully"}` or `400 Bad Request` |

### 5. Spring Batch & Excel Import (`/api/batch`)

| Method | Endpoint | Auth | Payload | Success Response |
|---|---|---|---|---|
| `POST` | `/api/batch/run` | Public | *None* | `200 OK` -> `{"jobName":"noteProcessingJob","executionId":1,"status":"COMPLETED"}` |
| `POST` | `/api/batch/import/notes` | `Bearer <jwt>` | `multipart/form-data`: `file` (`.xlsx` with columns `Title`, `Description`) | `200 OK` -> `{"message":"Excel import job executed","jobName":"excelNoteImportJob","executionId":2,"status":"COMPLETED"}` |

### Standardized Error Format (`ApiErrorResponseDto`)

```json
{
  "timestamp": "2026-12-03T07:37:51.7583301",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid email or password",
  "path": "/api/users/login",
  "validationErrors": null
}
```

---

## M. Testing

### Testing Stack

- **Frameworks:** JUnit 5 (Jupiter), Mockito, Spring Boot Test (`@SpringBootTest`, `@DataJpaTest`), Jakarta Validation
- **In-Memory Test DB:** H2 (`com.h2database:h2` in `test` scope, running in `MODE=MySQL`) so the entire suite executes without external database credentials.

### Test Suite Coverage (69 Tests Across 15 Classes)

| Test Class | Scope | Tests |
|---|---|---|
| `NoteControllerTest` | Note creation, fetching, pin/archive/trash endpoints | 6 |
| `UserControllerTest` | User registration (`201`) and login (`200`) endpoints | 2 |
| `RequestDtoValidationTest` | `@NotBlank` and `@Email` constraints on request DTOs | 7 |
| `ResponseDtoTest` | `UserResponseDto` and `LoginResponseDto` accessors | 4 |
| `NoteTest` & `UserTest` | Entity constructors, defaults, and accessors | 6 |
| `GlobalExceptionHandlerTest` | Conflict, unauthorized, validation, and generic error mapping | 4 |
| `FundooNotesApplicationTests` | Full Spring Boot context wiring with H2 | 1 |
| `PasswordHashGeneratorTest` | BCrypt hash generation and match verification | 1 |
| `NoteRepositoryTest` | JPA persistence, user queries, active filtering, title search | 4 |
| `UserRepositoryTest` | JPA persistence, `findByEmail`, `findById` | 4 |
| `JwtTokenServiceTest` | Token issuance, subject extraction, expiry, blank secret guard | 6 |
| `NoteServiceImplTest` | Note CRUD, toggles, ownership isolation, JWT rejection | 15 |
| `PasswordServiceImplTest` | BCrypt encoding, matching, and salt randomness | 4 |
| `UserServiceImplTest` | Registration, duplicate email rejection, JMS publish, login | 5 |

### Running Tests

```powershell
.\mvnw.cmd clean test
```

Verified output:
```text
Tests run: 69, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## N. Demonstrations and Verification

No fabricated screenshots are included. All runtime behavior was verified directly against the built codebase:

- **Full Maven Build & Test Verification:** `mvn clean test package` compiled all 57 main source files and 15 test classes, passed all **69/69 tests**, and built `target/fundoo-notes-0.0.1-SNAPSHOT.jar`.
- **Live Server Smoke Test (`mvn spring-boot:test-run` on port `18082`):**
  - `POST /api/batch/run` returned `{"status":"COMPLETED","executionId":1,"jobName":"noteProcessingJob"}` after executing `sampleNoteItemReader` $\rightarrow$ `uppercaseNoteItemProcessor` $\rightarrow$ `loggingNoteItemWriter`.
  - `POST /api/users/login` triggered `LoggingAspect`, `PerformanceAspect`, Hibernate SQL lookup, and `GlobalExceptionHandler`, returning HTTP `401` with structured `ApiErrorResponseDto` JSON.
- **Postman Collection:** Import `fundoo_notes_postman_collection.json` from the `develop` branch to exercise all endpoints interactively.

---

## O. Future Enhancements

- Add forgot-password and password-reset endpoints integrating `OtpServiceImpl` directly with `UserServiceImpl`.
- Persist reminder schedules in MySQL with a scheduled dispatcher (e.g., Spring `@Scheduled` or Quartz) alongside RabbitMQ delivery.
- Add endpoints exposing `NoteRepository.findByUserIdAndArchivedFalseAndTrashedFalse` and `findByUserIdAndTitleContainingIgnoreCase` search/filtering, plus note edit and permanent delete APIs.
- Support labels/collaborators and file/image note attachments.
- Switch Spring Cache from `simple` to Redis-backed distributed caching (`RedisCacheManager`) and add JWT logout blacklisting in Redis.
- Add dead-letter queues (DLQ) and retry policies for ActiveMQ and RabbitMQ consumers.
- Connect a React frontend (configured via `WebConfig` CORS origins) and add CI/CD pipeline workflows.

---

## P. Author Information & Attribution

**Author & Maintainer:** **Deepanwitha**  
**Repository:** [https://github.com/Deepanwitha06/Fundoo_Notes_Backend](https://github.com/Deepanwitha06/Fundoo_Notes_Backend)

### Original Source Attribution

This project was migrated, refactored, documented, and enhanced from the original BridgeLabz Fundoo Notes Backend project authored by **Asher Mustafa** ([`AsherMustafa7/Bridgelabz_Fundoo_Notes_Backends`](https://github.com/AsherMustafa7/Bridgelabz_Fundoo_Notes_Backends)). See [`MIGRATION_NOTES.md`](https://github.com/Deepanwitha06/Fundoo_Notes_Backend/blob/develop/MIGRATION_NOTES.md) on the `develop` branch for a complete breakdown of inherited components versus Deepanwitha's refactorings, bug fixes, privacy sanitization, and documentation updates.
