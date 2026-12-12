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

- [ ] Implement registration and login flows from the API specification.
- [ ] Hash passwords securely and never return password hashes in responses.
- [ ] Issue and validate JWT access tokens using configuration supplied outside
      source control.
- [ ] Define the `STUDENT`, `COMPANY`, and `ADMIN` roles and protect routes
      according to the specification.
- [ ] Ensure ownership checks prevent users from reading or changing another
      user's protected data.
- [ ] Add tests for successful authentication, invalid credentials, expired or
      invalid tokens, and role/ownership restrictions.

## 5. Student features

- [ ] Implement student profile creation, retrieval, and updates.
- [ ] Implement student skills and experience management.
- [ ] Implement resume upload or resume metadata handling as specified.
- [ ] Implement the student dashboard and its required summaries.
- [ ] Implement student job discovery and eligibility results.
- [ ] Implement application submission and the student's application views.
- [ ] Implement interview details and student notifications.
- [ ] Validate access, required fields, and update ownership for each operation.

## 6. Company and job features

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

## 7. Applications, interviews, and skill analysis

- [ ] Implement application state transitions and prevent invalid transitions.
- [ ] Implement interview creation, retrieval, and updates for authorized
      participants.
- [ ] Implement skill-gap analysis using the specified student and job data.
- [ ] Ensure derived results are consistent with the stored profile and job
      requirements.

## 8. Admin features

- [ ] Implement company approval and administration workflows.
- [ ] Implement student management operations permitted to administrators.
- [ ] Implement administrative statistics and summary endpoints.
- [ ] Enforce admin-only access at the API boundary and in relevant service
      operations.
- [ ] Record relevant administrative state changes if audit history is required
      by the specification.

## 9. Notifications

- [ ] Implement notification creation for the events required by the
      specification.
- [ ] Implement authorized notification listing and read/unread updates.
- [ ] Verify notification recipients and prevent cross-user access.

## 10. Tests and delivery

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
- [ ] Implement test attempts, timing rules, scoring, and result handling from
      the optional specification.
- [ ] Integrate test results into eligibility only where the specification
      explicitly requires it.
- [ ] Add tests for timing boundaries, attempt rules, scoring, and eligibility.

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
