# DevConnect codebase guide

See the project [README](../README.md) for setup instructions, database configuration, API routes, request/response fields, verification results, and the Postman collection.

## Application architecture

DevConnect is a Spring Boot REST API using Spring MVC, Spring Data JPA, Hibernate, and PostgreSQL. HTTP requests flow through controllers to services, which validate business rules, map DTOs to JPA entities, and use repositories for persistence. Responses are mapped to DTOs rather than serializing entity relationships.

```text
src/main/java/com/devconnect/DevConnect/
├── controller/       # Developer, project, health, and status HTTP endpoints
├── dto/              # API request and response types
├── model/            # Developer, project, skill, and project-member entities
├── repository/       # Spring Data JPA repositories and JPQL queries
├── service/          # Service interfaces and persistence/mapping logic
└── DevConnectApplication.java
```

## Domain relationships

- Developers can have multiple skills; skills can be shared by developers.
- A project has one owner and can use multiple skills.
- Project membership is modeled by `ProjectMember`, which relates a developer to a project and stores the member role and join time.
- Project lookup by developer includes projects they own or where they are a member.

## Configuration and tests

Local PostgreSQL settings are externalized through `DEVCONNECT_DB_URL`, `DEVCONNECT_DB_USERNAME`, and `DEVCONNECT_DB_PASSWORD`; see the README for defaults and setup. Automated tests use an isolated in-memory H2 database and do not require local PostgreSQL.
