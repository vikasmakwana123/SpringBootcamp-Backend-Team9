# Student Placement Portal Backend To-Do List

Implementation checklist based on the Student Placement Portal API and Routes
specification. The backend is a Java 21 / Spring Boot application using
PostgreSQL. The React frontend is outside this backend checklist; its routes and
API needs should be used as contract inputs when implementing the API.

## 1. Project foundation

- [ ] Confirm Java 21 and the Maven wrapper are the supported local build setup.
- [ ] Configure PostgreSQL connection settings through environment variables;
      keep credentials out of source control.
- [ ] Add and verify the required dependencies for Spring Security, JWT,
      validation, database migrations, and API documentation.
- [ ] Set up separate local and deployment configuration where needed.
- [ ] Confirm the application starts and connects to the configured database.

## 2. Database and persistence

- [ ] Translate all 15 relational tables in the specification into a database
      model, including columns, constraints, foreign keys, and relationships.
- [ ] Define enums and status values to match the specification.
- [ ] Create JPA entities with explicit relationship ownership and sensible
      fetch behavior.
- [ ] Add Spring Data repositories for entity persistence and query methods.
- [ ] Use custom DAO components only for persistence logic that does not fit
      cleanly in a Spring Data repository.
- [ ] Add Flyway migrations for the schema; do not rely on Hibernate schema
      updates as the production migration strategy.
- [ ] Add indexes and uniqueness constraints for frequently queried and
      business-critical fields.
- [ ] Verify mappings and migrations against a clean PostgreSQL database.

## 3. Shared API foundations

- [ ] Define request and response DTOs for every API operation; never serialize
      JPA entities directly.
- [ ] Add request validation and consistent handling of invalid input.
- [ ] Add a shared error response format and global exception handling.
- [ ] Implement pagination and sorting for collection endpoints that need them.
- [ ] Define consistent date/time, identifier, and enum serialization.
- [ ] Document endpoints, parameters, DTO schemas, and authentication
      requirements with OpenAPI.

## 4. Authentication and authorization

- [x] Implement registration and login flows (`POST /api/auth/register` and
      `POST /api/auth/login`); public registration is limited to students and
      companies.
- [x] Hash passwords securely and never return password hashes in responses.
- [x] Issue and validate JWT access tokens using configuration supplied outside
      source control.
- [ ] Define the `STUDENT`, `COMPANY`, and `ADMIN` roles and protect routes
      according to the specification.
- [ ] Ensure ownership checks prevent users from reading or changing another
      user's protected data.
- [ ] Add tests for successful authentication, invalid credentials, expired or
      invalid tokens, and role/ownership restrictions.

## 5. API routes and request/response DTO contracts

- [ ] Implement and document every route below using the named request and
      response DTOs; use DTOs rather than serializing entities.
- [ ] Apply the listed role checks and ownership checks to every route.
- [ ] Use `Page<T>` for paginated list responses, with `page` (zero-based),
      `size`, and applicable `sort` and filter query parameters.

### Authentication

| Method and route | Access | Request | Response |
|---|---|---|---|
| `POST /api/auth/register` | Public | `RegisterRequest` (STUDENT or COMPANY fields) | `RegisterResponse` (201) |
| `POST /api/auth/login` | Public | `LoginRequest` | `LoginResponse` containing token and user |
| `GET /api/auth/me` | Any authenticated user | None | `CurrentUserResponse` |

### Student

| Method and route | Access | Request | Response |
|---|---|---|---|
| `GET /api/student/dashboard` | STUDENT | None | `StudentDashboardResponse` |
| `GET /api/student/profile` | STUDENT | None | `StudentProfileResponse` |
| `PUT /api/student/profile` | STUDENT | `UpdateStudentProfileRequest` | `StudentProfileResponse` |
| `POST /api/student/resume` | STUDENT | Multipart PDF file, max 5 MB | `ResumeUploadResponse` |
| `GET /api/student/resume` | STUDENT | None | PDF stream |
| `GET /api/student/skills` | STUDENT | None | List of `StudentSkillResponse` |
| `POST /api/student/skills` | STUDENT | `AddStudentSkillRequest` | `StudentSkillResponse` (201) |
| `PUT /api/student/skills/{skillId}` | STUDENT | `UpdateStudentSkillRequest` | `StudentSkillResponse` |
| `DELETE /api/student/skills/{skillId}` | STUDENT | None | 204, no body |
| `GET /api/student/experiences` | STUDENT | None | List of `StudentExperienceResponse` |
| `POST /api/student/experiences` | STUDENT | `CreateStudentExperienceRequest` | `StudentExperienceResponse` (201) |
| `PUT /api/student/experiences/{id}` | STUDENT | `UpdateStudentExperienceRequest` | `StudentExperienceResponse` |
| `DELETE /api/student/experiences/{id}` | STUDENT | None | 204, no body |
| `GET /api/student/applications` | STUDENT | Optional `status`, `page`, `size` | `Page<StudentApplicationResponse>` |
| `DELETE /api/applications/{id}` | STUDENT (own application) | None | 204, no body; only while APPLIED |
| `GET /api/student/saved-jobs` | STUDENT | `page`, `size` | `Page<JobCardResponse>` |
| `POST /api/student/saved-jobs/{jobId}` | STUDENT | None | 204, no body |
| `DELETE /api/student/saved-jobs/{jobId}` | STUDENT | None | 204, no body |

### Skills, jobs, and applications

| Method and route | Access | Request | Response |
|---|---|---|---|
| `GET /api/skills` | Any authenticated user | Optional `keyword`, `category`, `page`, `size` | `Page<SkillResponse>` |
| `GET /api/jobs` | STUDENT | Optional `keyword`, `type`, `minCtc`, `location`, `companyId`, `skillId`, `page`, `size`, `sort` | `Page<JobCardResponse>` |
| `GET /api/jobs/eligible` | STUDENT | `page`, `size` | `Page<JobCardResponse>` |
| `GET /api/jobs/{id}` | STUDENT | None | `JobDetailResponse` |
| `GET /api/jobs/{id}/eligibility` | STUDENT | None | `EligibilityResultResponse` |
| `POST /api/applications/{jobId}` | STUDENT | Optional `ApplyRequest` | `ApplyResponse` (201) |

### Company

| Method and route | Access | Request | Response |
|---|---|---|---|
| `GET /api/company/profile` | COMPANY | None | `CompanyProfileResponse` |
| `PUT /api/company/profile` | COMPANY | `UpdateCompanyProfileRequest` | `CompanyProfileResponse` |
| `POST /api/company/jobs` | APPROVED COMPANY | `CreateJobRequest` | `CompanyJobResponse` (201) |
| `GET /api/company/jobs` | COMPANY | Optional `status`, `approvalStatus`, `page`, `size` | `Page<CompanyJobResponse>` |
| `GET /api/company/jobs/{id}` | COMPANY (own job) | None | `CompanyJobDetailResponse` |
| `PUT /api/company/jobs/{id}` | APPROVED COMPANY (own job) | `UpdateJobRequest` | `CompanyJobResponse` |
| `PUT /api/company/jobs/{id}/status` | COMPANY (own job) | `UpdateJobStatusRequest` | `CompanyJobResponse` |
| `DELETE /api/company/jobs/{id}` | APPROVED COMPANY (own job) | None | 204; reject deletion if applications exist |
| `GET /api/company/jobs/{id}/applicants` | COMPANY (own job) | Optional `sort`, `status`, `minCgpa`, `branch`, `page`, `size` | `Page<ApplicantResponse>` |
| `PUT /api/company/applications/{id}/status` | COMPANY (own applicant) | `UpdateApplicationStatusRequest` | `ApplicationStatusResponse` |
| `POST /api/company/applications/{id}/interview` | COMPANY (own applicant) | `ScheduleInterviewRequest` | `InterviewResponse` (201) |
| `GET /api/company/applications/{id}/resume` | COMPANY (own applicant) | None | Applicant's PDF stream |
| `GET /api/company/dashboard` | COMPANY | None | `CompanyDashboardResponse` |

### Skill-gap, administrator, and notifications

| Method and route | Access | Request | Response |
|---|---|---|---|
| `GET /api/skill-gap/job/{jobId}` | STUDENT | None | `JobSkillGapResponse` |
| `GET /api/skill-gap/overview` | STUDENT | None | `SkillGapOverviewResponse` |
| `GET /api/skill-gap/role?title=...` | STUDENT | Required `title` query | `RoleReadinessResponse` |
| `GET /api/admin/skill-demand` | ADMIN | Optional `limit` | List of `SkillDemandResponse` |
| `GET /api/admin/companies` | ADMIN | Optional `approvalStatus`, `page`, `size` | `Page<AdminCompanyResponse>` |
| `PUT /api/admin/companies/{id}/approve` | ADMIN | None | `AdminCompanyResponse` |
| `PUT /api/admin/companies/{id}/reject` | ADMIN | `RejectRequest` | `AdminCompanyResponse` |
| `GET /api/admin/jobs` | ADMIN | Optional `approvalStatus`, `status`, `companyId`, `page`, `size` | `Page<AdminJobResponse>` |
| `PUT /api/admin/jobs/{id}/approve` | ADMIN | None | `AdminJobResponse` |
| `PUT /api/admin/jobs/{id}/reject` | ADMIN | `RejectRequest` | `AdminJobResponse` |
| `GET /api/admin/students` | ADMIN | Optional `keyword`, `branch`, `gradYear`, `placed`, `enabled`, `page`, `size` | `Page<AdminStudentResponse>` |
| `GET /api/admin/students/{id}` | ADMIN | None | `AdminStudentDetailResponse` |
| `PUT /api/admin/students/{id}/enabled` | ADMIN | `SetStudentEnabledRequest` | `StudentEnabledResponse` |
| `POST /api/admin/students/bulk` | ADMIN | Multipart CSV | `BulkStudentImportResponse` |
| `GET /api/admin/stats` | ADMIN | Optional `gradYear` | `AdminStatsResponse` |
| `POST /api/admin/skills` | ADMIN | `CreateSkillRequest` | `SkillResponse` (201) |
| `DELETE /api/admin/skills/{id}` | ADMIN | None | 204; only if unused |
| `POST /api/admin/skills/{id}/courses` | ADMIN | `CreateCourseRecommendationRequest` | `CourseRecommendationResponse` (201) |
| `GET /api/notifications` | Any authenticated user | Optional `unreadOnly`, `page`, `size` | `Page<NotificationResponse>` |
| `GET /api/notifications/unread-count` | Any authenticated user | None | `UnreadCountResponse` |
| `PUT /api/notifications/{id}/read` | Any authenticated user (own notification) | None | `NotificationResponse` |
| `PUT /api/notifications/read-all` | Any authenticated user | None | 204, no body |

### Required payload shapes

Use the specification's field names and types. These examples define the
minimum API contract; add validation annotations and response fields as needed
to match each DTO's complete resource representation.

`POST /api/auth/register` student request:

```json
{
  "role": "STUDENT",
  "email": "riya@college.edu",
  "password": "Pass@1234",
  "fullName": "Riya Sharma",
  "rollNumber": "21CS045",
  "branch": "CSE",
  "cgpa": 8.4,
  "backlogs": 0,
  "gradYear": 2027
}
```

`POST /api/auth/register` company request:

```json
{
  "role": "COMPANY",
  "email": "hr@acme.com",
  "password": "Pass@1234",
  "companyName": "Acme Tech",
  "website": "https://acme.com",
  "description": "Product company",
  "location": "Pune"
}
```

Registration response (company `approvalStatus` is `PENDING`):

```json
{
  "id": 12,
  "email": "riya@college.edu",
  "role": "STUDENT",
  "approvalStatus": null,
  "message": "Registered successfully"
}
```

`POST /api/auth/login` request:

```json
{ "email": "riya@college.edu", "password": "Pass@1234" }
```

`LoginResponse`:

```json
{
  "token": "eyJhbGciOi...",
  "type": "Bearer",
  "user": { "id": 12, "email": "riya@college.edu", "role": "STUDENT", "name": "Riya Sharma" }
}
```

`PUT /api/student/profile` request (server-managed fields excluded):

```json
{
  "fullName": "Riya Sharma",
  "rollNumber": "21CS045",
  "phone": "9876543210",
  "branch": "CSE",
  "cgpa": 8.4,
  "tenthPct": 91.0,
  "twelfthPct": 88.5,
  "backlogs": 0,
  "gradYear": 2027,
  "github": "https://github.com/riya",
  "linkedin": "https://linkedin.com/in/riya",
  "about": "Full stack learner"
}
```

`POST /api/student/skills` request:

```json
{ "skillId": 3, "level": "INTERMEDIATE" }
```

`PUT /api/student/skills/{skillId}` request:

```json
{ "level": "ADVANCED" }
```

`POST /api/student/experiences` request:

```json
{
  "type": "PROJECT",
  "title": "Placement Portal",
  "description": "Spring Boot + React",
  "url": "https://github.com/riya/portal",
  "startDate": "2026-06-01",
  "endDate": "2026-08-15"
}
```

`GET /api/student/profile` response:

```json
{
  "id": 7,
  "email": "riya@college.edu",
  "fullName": "Riya Sharma",
  "rollNumber": "21CS045",
  "phone": "9876543210",
  "branch": "CSE",
  "cgpa": 8.4,
  "tenthPct": 91.0,
  "twelfthPct": 88.5,
  "backlogs": 0,
  "gradYear": 2027,
  "github": "https://github.com/riya",
  "linkedin": "https://linkedin.com/in/riya",
  "about": "Full stack learner",
  "resumeUrl": "/api/student/resume",
  "isPlaced": false,
  "profileCompletion": 85
}
```

`StudentSkillResponse` example:

```json
{
  "skillId": 3,
  "name": "Spring Boot",
  "category": "Framework",
  "level": "INTERMEDIATE"
}
```

`ResumeUploadResponse` example:

```json
{ "resumeUrl": "/api/student/resume", "fileName": "riya_resume.pdf" }
```

`POST /api/applications/{jobId}` request:

```json
{ "coverNote": "I built a similar REST service in my internship." }
```

`ApplyResponse`:

```json
{
  "applicationId": 88,
  "jobId": 5,
  "status": "APPLIED",
  "matchPercent": 78.5,
  "appliedAt": "2026-12-12T10:30:00Z"
}
```

`POST /api/company/jobs` request (`PUT` uses the same fields):

```json
{
  "title": "Java Developer",
  "description": "Build REST APIs...",
  "jobType": "FULL_TIME",
  "ctc": 6.5,
  "location": "Pune",
  "deadline": "2026-12-30",
  "openings": 5,
  "minCgpa": 7.0,
  "maxBacklogs": 0,
  "allowedBranches": ["CSE", "IT"],
  "gradYear": 2027,
  "skills": [
    { "skillId": 3, "mandatory": true, "minLevel": "INTERMEDIATE" },
    { "skillId": 1, "mandatory": false, "minLevel": "BEGINNER" }
  ]
}
```

`POST /api/company/jobs` response (201):

```json
{
  "id": 5,
  "title": "Java Developer",
  "status": "OPEN",
  "approvalStatus": "PENDING",
  "createdAt": "2026-12-12T10:00:00Z"
}
```

`PUT /api/company/applications/{id}/status` request:

```json
{ "status": "SHORTLISTED", "remarks": "Strong Java profile" }
```

`POST /api/company/applications/{id}/interview` request:

```json
{
  "dateTime": "2026-12-20T10:00:00Z",
  "mode": "ONLINE",
  "linkOrVenue": "https://meet.example.com/abc",
  "notes": "Bring your laptop"
}
```

`POST /api/company/applications/{id}/interview` response:

```json
{
  "interviewId": 14,
  "applicationId": 88,
  "status": "INTERVIEW_SCHEDULED",
  "dateTime": "2026-12-20T10:00:00Z"
}
```

Reject endpoint `RejectRequest`:

```json
{ "reason": "Incomplete company information" }
```

`SetStudentEnabledRequest`:

```json
{ "enabled": false }
```

`CreateSkillRequest`:

```json
{ "name": "Docker", "category": "Tools" }
```

Common paginated response:

```json
{
  "content": [],
  "number": 0,
  "size": 10,
  "totalElements": 42,
  "totalPages": 5,
  "last": false
}
```

`BulkStudentImportResponse`:

```json
{
  "created": 48,
  "skipped": 2,
  "errors": [{ "row": 7, "message": "Duplicate email riya@college.edu" }]
}
```

Other response DTO fields required by the specification:

- `JobDetailResponse`: job identifiers, title and description; company
  (`id`, `name`, `website`); job type, CTC, location, deadline, openings;
  criteria (`minCgpa`, `maxBacklogs`, `allowedBranches`, `gradYear`);
  `requiredSkills`; `eligibility` (`eligible`, `reasons`); and
  `alreadyApplied`.
- `StudentDashboardResponse`: profile completion, placement state, application
  count/status counts, eligible-job count, top matches, and upcoming
  interviews.
- `StudentApplicationResponse`: application/job/company identifiers and names,
  status, applied/updated timestamps, remarks, interview details, and status
  `timeline`.
- `ApplicantResponse`: application status, match percentage, applied time,
  cover note, and the student's profile, links, and skills.
- `ApplicationStatusResponse`: application ID, new status, remarks, and update
  time.
- `JobSkillGapResponse`: job identity/title, match percentage, and `matched`,
  `weak`, and `missing` skill collections; missing/weak skills include course
  recommendations when available.
- `AdminStatsResponse`: student/placement totals and percentage, company and
  pending approval totals, open jobs, applications, applications per job,
  branch placement breakdown, and package distribution.
- `NotificationResponse`: ID, message, type, link, read flag, and creation time.
- `CompanyDashboardResponse`: open jobs, pending approval, total applicants,
  shortlisted applicants, and interviews this week.

- [ ] Preserve the specified application state machine: APPLIED can move to
      SHORTLISTED or REJECTED; SHORTLISTED can move to
      INTERVIEW_SCHEDULED, SELECTED, or REJECTED; INTERVIEW_SCHEDULED can move
      to SELECTED or REJECTED; final states cannot transition further.
- [ ] Ensure application creation checks every eligibility rule and returns all
      failure reasons; a duplicate application returns 409.

- [ ] Return the documented job, applicant, skill-gap, admin-statistics, and
      notification response DTOs with their specified fields; include derived
      eligibility reasons, application status history, and skill match details
      rather than returning bare entities.
- [ ] Implement the shared error DTO with `timestamp`, `status`, `error`,
      `message`, and `path`; include invalid fields for validation errors and
      `error: "NOT_ELIGIBLE"` plus every failed rule in `reasons` for HTTP 422.
      For example:
      `{"timestamp":"...","status":404,"error":"Not Found","message":"Job 99 not found","path":"/api/jobs/99"}`.
- [ ] Enforce the specified status codes: 201 for creation, 204 for successful
      no-content deletes/updates, 400 for validation or invalid transitions,
      401 for missing/invalid tokens, 403 for role/ownership failures, 404 for
      missing resources, 409 for duplicates, and 422 for ineligibility.
- [ ] Keep read-only or server-managed response fields out of update requests
      (for example profile `id`, `email`, `resumeUrl`, `isPlaced`, and
      `profileCompletion`).
- [ ] Add controller contract tests for every route, including request
      validation, response DTO shape, pagination, status code, and role access.

## 6. Student features

- [ ] Implement student profile creation, retrieval, and updates.
- [ ] Implement student skills and experience management.
- [ ] Implement resume upload or resume metadata handling as specified.
- [ ] Implement the student dashboard and its required summaries.
- [ ] Implement student job discovery and eligibility results.
- [ ] Implement application submission and the student's application views.
- [ ] Implement interview details and student notifications.
- [ ] Validate access, required fields, and update ownership for each operation.

## 7. Company and job features

- [ ] Implement company profile management and any required approval state.
- [ ] Implement company job creation, retrieval, update, and lifecycle/status
      operations.
- [ ] Implement job eligibility criteria and matching against student data.
- [ ] Implement applicant listing and applicant details with company ownership
      checks.
- [ ] Implement application review/status updates and interview scheduling as
      defined by the routes specification.
- [ ] Add pagination and filtering for jobs and applicant collections where
      required.

## 8. Applications, interviews, and skill analysis

- [ ] Implement application state transitions and prevent invalid transitions.
- [ ] Implement interview creation, retrieval, and updates for authorized
      participants.
- [ ] Implement skill-gap analysis using the specified student and job data.
- [ ] Ensure derived results are consistent with the stored profile and job
      requirements.

## 9. Admin features

- Current implementation covers company account listing/approval/rejection and
  student account listing/detail/enable-disable. These routes currently return
  UUID account IDs and the account's `fullName`/email; richer company and
  student profile fields are pending their domain models. Configure
  `ADMIN_EMAIL` and `ADMIN_PASSWORD` to bootstrap the first admin account.
- [x] Add admin-only company approval/rejection and student enable/disable
      routes; enforce disabled-account blocking for login and existing JWTs.
- [x] Bootstrap the first admin from environment configuration without
      allowing public admin registration.
- [ ] Implement company approval and administration workflows.
- [ ] Implement student management operations permitted to administrators.
- [ ] Implement administrative statistics and summary endpoints.
- [ ] Enforce admin-only access at the API boundary and in relevant service
      operations.
- [ ] Record relevant administrative state changes if audit history is required
      by the specification.

## 10. Notifications

- [ ] Implement notification creation for the events required by the
      specification.
- [ ] Implement authorized notification listing and read/unread updates.
- [ ] Verify notification recipients and prevent cross-user access.

## 11. Tests and delivery

- [ ] Add unit tests for service rules, validation, eligibility, and state
      transitions.
- [ ] Add repository and migration tests against PostgreSQL-compatible test
      infrastructure.
- [ ] Add controller/API tests for DTO shapes, status codes, validation errors,
      pagination, authentication, and authorization.
- [ ] Run the Maven test suite and package the application.
- [ ] Verify all documented routes against the API specification and publish
      the generated OpenAPI documentation.
- [ ] Document environment variables, database setup, migration behavior, and
      how to run tests and the application.

## Optional extension: timed skill tests

- [ ] Add timed skill-test entities, persistence, and endpoints only after the
      core API is complete.
- [ ] If implementing the extension, add `POST /api/company/questions`,
      `GET /api/company/questions`, `PUT /api/company/questions/{id}`, and
      `DELETE /api/company/questions/{id}` for COMPANY/ADMIN question-bank
      management.
- [ ] Add `PUT /api/company/jobs/{id}/test` and
      `GET /api/company/jobs/{id}/test` for COMPANY test configuration.
- [ ] Add `POST /api/jobs/{jobId}/test/start`,
      `POST /api/test-attempts/{attemptId}/submit`, and
      `GET /api/jobs/{jobId}/test/result` for STUDENT attempts and results.
- [ ] Implement test attempts, timing rules, scoring, and result handling from
      the optional specification.
- [ ] Integrate test results into eligibility only where the specification
      explicitly requires it.
- [ ] Add tests for timing boundaries, attempt rules, scoring, and eligibility.

Optional DTO contracts from the specification:

- Question create/update request: `skillId`, `difficulty`, `text`, `options`,
  and `correctIndex`. Never return `correctIndex` to students.
- Test configuration request: `mode`, `easyCount`, `mediumCount`, `hardCount`,
  `passPercent`, `durationMinutes`, and `maxAttempts`.
- Test submission request: `answers`, each containing `questionId` and
  `selectedIndex`.
- Start response: `attemptId`, `expiresAt`, and questions with `id`,
  `difficulty`, `text`, and `options`.
- Submission response: `score`, `maxScore`, `percent`, `passed`, difficulty
  `breakdown`, and `attemptsLeft`.

## Recommended backend package structure

Keep the Spring Boot application class at the package root so component
scanning includes all feature packages. Organize business code by feature;
within each feature, separate controllers, DTOs, entities, repositories, and
services. In Spring Data applications, `repository` is the usual name for the
DAO/data-access layer.

```text
src/
├── main/
│   ├── java/com/vikasmakwana/studentplacementportal/
│   │   ├── StudentPlacementPortalApplication.java
│   │   ├── config/
│   │   │   ├── OpenApiConfig.java
│   │   │   └── ... shared application configuration
│   │   ├── security/
│   │   │   ├── SecurityConfig.java
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   └── ... token and authorization support
│   │   ├── common/
│   │   │   ├── dto/
│   │   │   └── ... shared pagination or response types, if needed
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── ... application-specific exceptions
│   │   ├── auth/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   └── service/
│   │   ├── student/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── company/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── job/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── application/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── interview/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── skill/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── notification/
│   │   │   ├── controller/
│   │   │   ├── dto/request/
│   │   │   ├── dto/response/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   └── admin/
│   │       ├── controller/
│   │       ├── dto/request/
│   │       ├── dto/response/
│   │       └── service/
│   └── resources/
│       ├── application.properties
│       └── db/migration/
│           └── V1__initial_schema.sql
└── test/
    └── java/com/vikasmakwana/studentplacementportal/
        ├── ... feature unit and integration tests
        └── ... security and API tests
```

Add a feature's `entity` and `repository` packages only when that feature owns
its persistence model. Keep cross-feature workflows in services and avoid
duplicating the same entity across packages. If the team prefers a literal
`dao` package, use it consistently in place of `repository`; do not maintain
both names for the same layer.
