# Placement & Internship Drive Tracker

REST API for managing campus placement drives, student eligibility checks, application tracking, and round-status transitions.

## Tech Stack
- **Java 21** & **Spring Boot 4.2.0**
- **Spring Data JPA / Hibernate** + **MySQL 8**
- **Jakarta Bean Validation** (`@Valid` on Java `record` DTOs)
- **Spring Profiles** (`dev` / `prod`) for environment config & notification DI

## Architecture Highlights
- **Layered design:** `controller` -> `service` -> `repository` -> MySQL, with `GlobalExceptionHandler` (`@RestControllerAdvice`) returning a uniform `ApiErrorResponse`.
- **Profile-based DI:** `NotificationSender` switches between `ConsoleNotificationSender` (`dev`) and `ProdNotificationSender` (`prod`) without changing `ApplicationService`.
- **Soft deletes:** Deleting a drive sets `isDeleted = true` and `status = CLOSED` so historical applications remain intact.
- **Lifecycle hooks:** `@PrePersist` sets `appliedAt` and defaults `roundStatus` to `APPLIED`; `@PostConstruct` logs the active-application cap on startup.

## Running Locally

### Prerequisites
- Java 21
- MySQL 8 running on `localhost:3306`

### Start with `dev` Profile
```bash
./mvnw spring-boot:run

*(Windows: `mvnw.cmd spring-boot:run`)*

- **Database:** `placement_tracker_dev` (auto-created if missing).
- **Seed data:** `DataSeeder` (`@Profile("dev")`) idempotently seeds 3 drives on startup (`Razorpay`, `Stripe`, `TCS Digital`).
- **Config:** Set `placement.max-active-applications` in `application.yml` (defaults to `3`).

### Profiles
| Profile | Notification Bean | Purpose |
| :--- | :--- | :--- |
| `dev` | `ConsoleNotificationSender` | Local MySQL, SQL logging, idempotent `DataSeeder` |
| `prod` | `ProdNotificationSender` | Production config without dev seed data |

## API Endpoints

### Job Drives (`/api/drives`)
| Method | Endpoint | Description | Success |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/drives` | Create a new placement drive | `201 Created` |
| `GET` | `/api/drives` | List active drives (optional `?maxMinCgpa=8.0`) | `200 OK` |
| `GET` | `/api/drives/{id}` | Get one active drive by ID | `200 OK` |
| `DELETE` | `/api/drives/{id}` | Soft-delete a drive (`isDeleted = true`, `CLOSED`) | `204 No Content` |

### Applications
| Method | Endpoint | Description | Success |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/drives/{driveId}/applications` | Submit a student application (runs eligibility & cap checks) | `201 Created` |
| `GET` | `/api/applications?rollNo={rollNo}` | List applications for a student roll number | `200 OK` |
| `PATCH` | `/api/applications/{id}/status` | Update `roundStatus` (blocks changes once terminal) | `200 OK` |

### Example Requests

**Submit Application** (`POST /api/drives/1/applications`)
```json
{
  "studentRollNo": "SYCS-042",
  "studentCgpa": 8.40,
  "resumeUrl": "https://example.com/resume.pdf"
}
```

**Update Application Status** (`PATCH /api/applications/1/status`)
```json
{
  "roundStatus": "SHORTLISTED"
}
```

## Error Codes
All errors return:
```json
{
  "timestamp": "2026-12-28T15:53:15",
  "status": 422,
  "error": "Unprocessable Content",
  "message": "CGPA 8.40 does not meet minimum requirement 8.50",
  "fieldErrors": null
}
```

| HTTP Status | Exception | When It Happens |
| :--- | :--- | :--- |
| `400 Bad Request` | `MethodArgumentNotValidException` | Request DTO fails Jakarta validation (`fieldErrors` populated) |
| `400 Bad Request` | `BusinessRuleException` | Closed/expired drive, active-application cap reached, or modifying a terminal status |
| `404 Not Found` | `ResourceNotFoundException` | Missing or soft-deleted drive / missing application |
| `409 Conflict` | `DuplicateApplicationException` | Student already applied to the same drive |
| `422 Unprocessable Content` | `EligibilityException` | Student CGPA is below the drive's `minCgpa` |
| `500 Internal Server Error` | `Exception` | Unexpected server error |

## Business Rules Enforced on Apply
1. Drive exists and is not soft-deleted (`404`).
2. Drive status is `OPEN` and `deadline` is in the future (`400`).
3. Student has not already applied to that drive (`409`).
4. `studentCgpa >= drive.minCgpa` using `BigDecimal.compareTo` (`422`).
5. Active applications (`APPLIED`, `SHORTLISTED`) for the student are below `placement.max-active-applications` (`400`).
