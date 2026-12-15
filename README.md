# DevConnect

DevConnect is a REST API for developer profiles and portfolio projects. It supports profile discovery by skill, project discovery by technology, project ownership and membership relationships, and health/status checks. The application uses Spring Boot, Spring MVC, Spring Data JPA, Hibernate, and PostgreSQL.

**Assigned group: A**

## Features

- Create, list, retrieve, fully update, and partially update developer profiles.
- Search developers by skill.
- Create, list, retrieve, fully update, and partially update projects.
- Search projects by technology and retrieve projects owned by or involving a developer.
- Enforce unique developer email addresses and phone numbers.
- Keep HTTP contracts separate from persistence entities with request and response DTOs.
- Persist application data in PostgreSQL.

## Technology and architecture

- Java 17+
- Spring Boot 4.1.2
- Maven wrapper
- Spring MVC REST controllers
- Service layer for business logic and DTO/entity mapping
- Spring Data JPA repositories and Hibernate
- PostgreSQL for local development; H2 for automated tests

Request flow: **HTTP controller → service → JPA repository → database**. Responses are mapped back to DTOs in the service layer.

### Project structure

```text
src/main/java/com/devconnect/DevConnect/
├── controller/       # Developer, project, health, and status endpoints
├── dto/              # API request and response contracts
├── model/            # JPA entities and project-member role
├── repository/       # Spring Data JPA queries
├── service/          # Service interfaces and implementations
└── DevConnectApplication.java
src/main/resources/application.properties
src/test/              # Context and API integration tests
```

### Domain relationships

- Developers can have multiple skills, and skills can be shared by developers.
- Projects have one developer owner and can use multiple skills.
- Project membership is modeled separately with a developer, project, role, and join timestamp.
- The projects-by-developer endpoint includes projects the developer owns or is a member of.

## Setup and run

Requirements: Java 17+, PostgreSQL, and a local PostgreSQL database/user.

1. In SQL Shell (psql), create a local database user and database:
   ```sql
   CREATE USER devconnect_a WITH LOGIN;
   CREATE DATABASE devconnecta OWNER devconnect_a;
   ```
   Set the database user's password interactively in SQL Shell with `\password devconnect_a`. Do not put your real password in this file or in source control.
2. Configure the database environment variables:
   - `DEVCONNECT_DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnecta`)
   - `DEVCONNECT_DB_USERNAME` (default: `devconnect_a`)
   - `DEVCONNECT_DB_PASSWORD` (required for your local database; no password is stored in this repository)
3. Start the API:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Hibernate updates the local schema on startup. Add skills before using the skill fields in API requests:
   ```sql
   INSERT INTO skills (name, category)
   VALUES ('Java', 'Backend'), ('Spring Boot', 'Backend');

   SELECT skill_id, name, category FROM skills;
   ```
   Use the returned `skill_id` values in `skillIds` and `techStackSkillIds`.

The defaults reflect the Group A local database configuration. Override the database environment variables if your local database or assigned group differs.

## API

All versioned routes use `/api/v1`. The list endpoints return an empty array with HTTP 200 when no records match.

### Health and status

| Method | Path | Purpose |
|---|---|---|
| GET | `/health` | Plain-text health check |
| GET | `/api/v1/status` | JSON application status and current time |

### Developers

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Retrieve a developer |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill name (case-insensitive) |
| POST | `/api/v1/developers` | Create a developer |
| PUT | `/api/v1/developers/{id}` | Replace editable developer fields |
| PATCH | `/api/v1/developers/{id}` | Partially update a developer |

Create and full-update request fields: `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, and `skillIds` (an array of existing skill IDs). Create requires the profile fields and experience; full update requires `name`, `email`, `phoneNumber`, `bio`, and `yearsOfExperience`. A full update replaces the skill list; an omitted `skillIds` clears it.

### Projects

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Retrieve a project |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by technology name (case-insensitive) |
| GET | `/api/v1/projects/developers/{id}` | Get projects owned by or involving a developer |
| POST | `/api/v1/projects` | Create a project |
| PUT | `/api/v1/projects/{id}` | Replace editable project fields |
| PATCH | `/api/v1/projects/{id}` | Partially update a project |

Create and full-update request fields: `projectTitle`, `description`, `ownerId` (an existing developer ID), `techStackSkillIds` (an array of existing skill IDs), and `githubUrl`. `projectTitle`, `description`, and `ownerId` are required. A full update replaces the tech-stack list; an omitted `techStackSkillIds` clears it.

### Update and response behavior

- PATCH accepts any subset of the editable fields. Omitted fields and explicit `null` values are ignored; use PUT to clear nullable URL fields. Send an empty skills array to clear skills.
- Developer responses include the generated `id`, profile data, skill summaries (`id`, `name`, `category`), timestamps, and owned-project count.
- Project responses include the generated `projectId`, title and description, `ownerId`, skill summaries, URL, and creation timestamp.
- Responses use bounded DTOs rather than serializing entity relationships.
- Successful reads and updates return 200; creates return 201. Missing records or related IDs return 404, duplicate developer email/phone returns 409, and invalid create requests return 400.

Example project request:

```json
{
  "projectTitle": "DevConnect API",
  "description": "A portfolio project API",
  "ownerId": 1,
  "techStackSkillIds": [1, 2],
  "githubUrl": "https://github.com/example/devconnect-api"
}
```

## Build and tests

Run all tests with the in-memory H2 database (PostgreSQL is not required for tests):

```powershell
.\mvnw.cmd test
```

The tests cover application startup and API behavior for developer and project create/read/list/search/PUT/PATCH flows, skill searches, project membership lookup, duplicate conflicts, and missing IDs.

### Checks performed

- `.\mvnw.cmd clean test` passes. The API integration test exercises create, list, retrieve, matching and nonmatching skill searches, PUT, PATCH with untouched fields, duplicate conflicts, unknown IDs, project-by-developer lookup, and DTO response boundaries using H2.
- The application was started against local PostgreSQL. Developer and project records were created and confirmed retrievable after restarting the application against the same database.

## Postman request collection

Import [`postman/DevConnect.postman_collection.json`](./postman/DevConnect.postman_collection.json) into Postman. With the API running, run the requests in order. The collection creates a uniquely named developer and a project, saves their IDs automatically, checks retrieval/list/PATCH/project lookup behavior, and includes two persistence-check requests. Stop and restart the API against the same PostgreSQL database, then rerun **Persistence check - developer** and **Persistence check - project** individually. The collection uses no credentials and needs no skill seed data.

## Scope and remaining limitations

The required Lab 01 Developer and Project endpoints are implemented. Skill records must be seeded directly in PostgreSQL because this lab does not include skill-management endpoints. Project-member records are represented and included in project lookup, but there are no endpoints to manage memberships. Authentication, pagination, Bean Validation for every request type, and global exception handling are outside this lab's requested scope.
