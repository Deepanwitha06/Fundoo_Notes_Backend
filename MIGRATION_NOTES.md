# Migration Notes — Fundoo Notes Backend

**Target Repository:** `https://github.com/Deepanwitha06/Fundoo_Notes_Backend`  
**Source Repository:** `https://github.com/AsherMustafa7/Bridgelabz_Fundoo_Notes_Backends`  
**Maintainer:** Deepanwitha  
**Original Author Attribution:** Asher Mustafa (original BridgeLabz Fundoo Notes Backend implementation)

---

## 1. Inherited Architecture & Migrated Components

The complete Spring Boot 4.1.2 (Java 21, Maven) layered backend architecture and directory hierarchy were preserved identically across all packages and root resources:

- **Build & Tooling:** `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, `.gitattributes`, `.gitignore`, `start_services.ps1`, `fundoo_notes_postman_collection.json`
- **Application Entrypoint & Properties:** `FundooNotesApplication.java`, `src/main/resources/application.properties`
- **Entities & Repositories:** `User.java`, `Note.java`, `UserRepository.java`, `NoteRepository.java`
- **DTOs & Events:** `UserRegisterRequestDto.java`, `LoginRequestDto.java`, `NoteRequestDto.java`, `ReminderRequestDto.java`, `NoteExcelRow.java`, `UserResponseDto.java`, `LoginResponseDto.java`, `NoteResponseDto.java`, `ApiErrorResponseDto.java`, `UserRegistrationEvent.java`, `ReminderEvent.java`
- **Exception Handling:** `GlobalExceptionHandler.java`, `DuplicateEmailException.java`, `InvalidCredentialsException.java`, `NoteNotFoundException.java`
- **Configuration & Aspects:** `PasswordConfig.java`, `JmsConfig.java`, `ObjectMapperConfig.java`, `RabbitMQConfig.java`, `RedisConfig.java`, `CacheConfig.java`, `BatchConfig.java`, `ExcelNoteImportConfig.java`, `WebConfig.java`, `LoggingAspect.java`, `PerformanceAspect.java`
- **Controllers:** `UserController.java`, `NoteController.java`, `ReminderController.java`, `RedisController.java`, `BatchJobController.java`, `ExcelImportController.java`
- **Services & Implementations:** `UserService`/`UserServiceImpl`, `NoteService`/`NoteServiceImpl`, `PasswordService`/`PasswordServiceImpl`, `TokenService`/`JwtTokenService`, `RedisService`/`RedisServiceImpl`, `OtpService`/`OtpServiceImpl`, `EmailService`/`EmailServiceImpl`, `UserRegistrationEventPublisher`/`JmsUserRegistrationEventPublisher`/`UserRegistrationEventConsumer`, `ReminderEventPublisher`/`RabbitMQReminderProducer`/`RabbitMQReminderConsumer`
- **Test Suite:** All 15 test classes under `src/test/java/com/fundoo/notes/`

All migration work on `develop` was replayed through 16 dedicated `feature/*` branches merged into `develop` with `--no-ff` merge commits using the `[Deepanwitha]: ...` commit convention, while `main` remains dedicated exclusively to `README.md`.

---

## 2. Variable, Method, and Style Refactoring (Deepanwitha's Modifications)

### Service & Method Renaming
| Component | Original Name | Refactored Name |
|---|---|---|
| `PasswordService` / `PasswordServiceImpl` | `encodePassword`, `matchesPassword` | `hashPassword`, `verifyPassword` |
| `TokenService` / `JwtTokenService` | `generateToken`, `extractSubject`, `isTokenValid` | `issueToken`, `extractUserEmail`, `validateToken` |
| `UserService` / `UserServiceImpl` | `register`, `login` | `registerUser`, `authenticateUser` |
| `NoteService` / `NoteServiceImpl` | `getAllNotes`, `togglePin`, `toggleArchive`, `toggleTrash` | `fetchUserNotes`, `toggleNotePinStatus`, `toggleNoteArchiveStatus`, `toggleNoteTrashStatus` |
| `NoteServiceImpl` internals | `findUserFromToken`, `findNoteForUser`, `mapToResponse`, `getUserIdFromToken` | `resolveAuthenticatedUser`, `findOwnedNote`, `convertToNoteResponse`, `resolveUserIdFromToken` |
| `RedisService` / `RedisServiceImpl` | `save`, `get`, `delete`, `exists`, `setExpiry` | `storeValue`, `retrieveValue`, `removeKey`, `hasKey`, `updateExpiration` |
| `OtpService` / `OtpServiceImpl` | `generateOtp`, `verifyOtp` | `generateAndStoreOtp`, `validateAndConsumeOtp` |
| `EmailService` / `EmailServiceImpl` | `sendOtpEmail`, `sendReminderEmail` | `dispatchOtpEmail`, `dispatchReminderEmail` |
| `UserRegistrationEventPublisher` & Consumer | `publish`, `consume` | `publishRegistrationEvent`, `handleRegistrationEvent` |
| `ReminderEventPublisher` & Consumer | `publish`, `consume` | `publishReminderEvent`, `handleReminderEvent` |
| Controllers (`User`, `Note`, `Redis`, `Reminder`, `BatchJob`, `ExcelImport`) | `register`, `login`, `getAllNotes`, `togglePin/Archive/Trash`, `save/get/delete/generateOtp/verifyOtp`, `createReminder`, `runBatchJob`, `importNotes` | `registerUser`, `authenticateUser`, `fetchAllNotes`, `togglePinStatus/toggleArchiveStatus/toggleTrashStatus`, `storeCacheEntry/fetchCacheEntry/deleteCacheEntry/requestOtp/confirmOtp`, `scheduleReminder`, `triggerNoteProcessingJob`, `importNotesFromExcel` |

### Variable & Field Clarity
- Replaced generic/short names across classes and tests (`user` -> `persistedUser`/`ownerUser`/`authenticatedUser`, `requestDto` -> `registrationRequest`/`loginRequest`/`noteRequest`, `response` -> `registeredUser`/`loginResponse`/`errorResponse`, `secretKey` -> `hmacSigningKey`, `expirationMillis` -> `tokenValidityMillis`, `otpExpiration` -> `otpValiditySeconds`, `tempFile` -> `temporaryWorkbookPath`, `executionTime` -> `elapsedMillis`, `logger` -> `LOGGER`).
- Standardized `@author Deepanwitha` Javadocs across all production and test classes, removing redundant per-getter comments and source-author tag prefixes (`// [Asher Mustafa]: ...`).

---

## 3. Structural & Code-Quality Improvements

1. **Deduplicated Note State Updates (`NoteServiceImpl`):** Extracted `updateNoteLifecycleState(Long noteId, String authorizationHeader, String stateOperation, Consumer<Note> stateUpdater)` to eliminate repetitive lookup, logging, save, and DTO mapping logic across pin, archive, and trash operations.
2. **Deduplicated Email Construction (`EmailServiceImpl`):** Extracted `createBaseMailMessage(...)` and shared `DateTimeFormatter` constant.
3. **Unified Error Response Construction (`GlobalExceptionHandler`):** Removed duplicate package import, unified `handleNoteNotFound` to use `buildErrorResponse(...)`, and added `handleIllegalArgument` (`400 Bad Request`) for validation/request errors in `ReminderController` and `ExcelImportController`.
4. **Controller Helper Extraction:** Extracted `extractBearerToken(...)` in `ReminderController` and `extractValidBearerToken(...)` / `validateExcelUpload(...)` in `ExcelImportController`.
5. **Spring Batch Bean Disambiguation & Resource Safety:** Added explicit `@Qualifier("noteProcessingJob")` in `BatchJobController`, ensured Apache POI `Workbook` closure on read errors in `ExcelNoteImportConfig`, and resolved the owner `User` once per job step instead of per row.
6. **Externalized CORS & Listener Configuration:** Externalized allowed CORS origins in `WebConfig` (`app.cors.allowed-origins`) and added configurable `autoStartup` in `RabbitMQConfig` (`spring.rabbitmq.listener.simple.auto-startup`).

---

## 4. Privacy & Personalization Changes

- Removed hardcoded default MySQL password (`asher`), hardcoded default JWT secret, and personal sender email (`projectdbms06@gmail.com`) from `src/main/resources/application.properties`.
- Replaced personal references (`Asher`, `ashermustafa7@gmail.com`, `asher@example.com`, `utakarsh-...`) in tests and `fundoo_notes_postman_collection.json` with Deepanwitha / synthetic `example.com` values.
- Created `.env.example` documenting all required environment variables and updated `.gitignore` with `!.env.example` so the template is tracked while `.env*` secrets remain ignored.
- Refactored `start_services.ps1` to remove hardcoded local drive paths (`D:\Tools\...`, `jdk-25.0.5.0.3`) and instead load `.env` and respect `JAVA_HOME`, `ERLANG_HOME`, `RABBITMQ_HOME`, and `ACTIVEMQ_HOME`.

---

## 5. Bugs Fixed & Verification Results

1. **Fixed `UserServiceImplTest` NullPointerException:** In the source repository, `UserServiceImplTest` omitted the `UserRegistrationEventPublisher` mock after JMS integration was added, causing `shouldRegisterUserWithEncodedPassword` to fail with a `NullPointerException`. Added `@Mock private UserRegistrationEventPublisher registrationEventPublisher;` and verified event publishing assertions.
2. **Added Fail-Fast Blank JWT Secret Guard:** `JwtTokenService` now throws a descriptive `IllegalStateException` if `app.jwt.secret` is blank instead of failing cryptically during key decoding, covered by a new unit test (`shouldRejectBlankSecretConfiguration`).
3. **Self-Contained Test Database Configuration:** Added `com.h2database:h2` (`test` scope) in `pom.xml` and `@TestPropertySource` H2 MySQL-mode configuration on `FundooNotesApplicationTests`, `UserRepositoryTest`, and `NoteRepositoryTest` so tests run deterministically without requiring personal local MySQL credentials.
4. **Build & Test Verification (`mvn clean test package`):**
   - Compiled 57 main source files and 15 test source files cleanly on Java 21.0.12.1.
   - **Test Summary:** `Tests run: 69, Failures: 0, Errors: 0, Skipped: 0`.
   - Packaged executable JAR `target/fundoo-notes-0.0.1-SNAPSHOT.jar` (`BUILD SUCCESS`).
5. **Live Application Smoke Test (`mvn spring-boot:test-run` on port `18082`):**
   - Verified Tomcat startup, JPA/Hibernate H2 schema creation, Spring Batch `POST /api/batch/run` (`{"status":"COMPLETED","executionId":1,"jobName":"noteProcessingJob"}`), AOP `LoggingAspect` + `PerformanceAspect` execution logs, and `GlobalExceptionHandler` HTTP `401` JSON error response on `POST /api/users/login`.
