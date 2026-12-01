# DevConnect — Codebase Explained

## 1. Project Overview

**DevConnect** is a Spring Boot REST API for managing developer profiles and their projects. It lets you register developers, look them up by ID, search them by skill, and manage projects associated with developers. All data is stored in-memory (lost on server restart).

### Metadata

| Field | Value |
|-------|-------|
| Build tool | Maven (`./mvnw`, `pom.xml`) |
| Framework | Spring Boot 4.1.2 |
| Java version | 17 |
| Group / Artifact | `com.devconnect` / `DevConnect` |
| Version | `0.0.1-SNAPSHOT` |
| Packaging | JAR (default) |
| Main class | `com.devconnect.DevConnect.DevConnectApplication` |

---

## 2. Directory Structure

```
DevConnect/
├── docs/
│   └── Codebase_Explained.md        # This file
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── devconnect/
│   │               └── DevConnect/
│   │                   ├── DevConnectApplication.java   # Spring Boot entry point
│   │                   ├── controller/
│   │                   │   ├── HealthController.java    # Health / status endpoints
│   │                   │   ├── DeveloperController.java # Developer CRUD + search
│   │                   │   └── ProjectController.java   # Project CRUD + search
│   │                   ├── model/
│   │                   │   ├── Developer.java           # Developer entity
│   │                   │   └── Project.java             # Project entity
│   │                   ├── service/
│   │                   │   ├── DeveloperService.java    # Developer service interface
│   │                   │   └── ProjectService.java      # Project service interface
│   │                   └── service/
│   │                       └── Impl/
│   │                           ├── DeveloperServiceImpl.java  # In-memory developer service
│   │                           └── ProjectServiceImpl.java    # In-memory project service
│   └── test/
│       └── java/
│           └── com/
│               └── devconnect/
│                   └── DevConnect/
│                       └── DevConnectApplicationTests.java  # Context load test
├── target/                            # Build output (generated)
├── mvnw                               # Maven wrapper (Unix)
├── mvnw.cmd                           # Maven wrapper (Windows)
├── pom.xml                            # Maven project descriptor
└── .gitattributes / .gitignore
```

---

## 3. Layered Architecture

The project follows a standard layered Spring Boot architecture:

```
Controller Layer  (REST endpoints, HTTP layer)
        ↓
Service Layer   (Business logic, in-memory storage)
        ↓
Model Layer     (Data entities / POJOs)
```

- **Controller** — Receives HTTP requests, calls the service, returns HTTP responses.
- **Service** — Contains business logic and the in-memory data store (`ConcurrentHashMap`).
- **Model** — Plain Java objects representing data (Developer, Project).

---

## 4. File-by-File Breakdown

### 4.1 `DevConnectApplication.java`

**Path:** `src/main/java/com/devconnect/DevConnect/DevConnectApplication.java`

The Spring Boot entry point. Annotated with `@SpringBootApplication`, which enables:
- `@SpringBootConfiguration`
- `@EnableAutoConfiguration`
- `@ComponentScan` (scans `com.devconnect.DevConnect` and sub-packages)

Contains the `main` method that calls `SpringApplication.run()` to start the embedded Tomcat server.

---

### 4.2 Model Layer

#### `Developer.java`

**Path:** `src/main/java/com/devconnect/DevConnect/model/Developer.java`

Represents a developer profile.

**Fields:**
| Field | Type | Description |
|-------|------|-------------|
| `id` | `Long` | Auto-generated developer ID |
| `name` | `String` | Developer's name |
| `email` | `String` | Developer's email |
| `phoneNumber` | `String` | Developer's phone number |
| `bio` | `String` | Short biography |
| `skills` | `List<String>` | List of skills |
| `linkedInURL` | `String` | LinkedIn profile URL |
| `gitHubURL` | `String` | GitHub profile URL |
| `createdAt` | `LocalDateTime` | Timestamp when the developer was created (auto-set) |

**Constructors:**
- `Developer()` — default; sets `createdAt = now()`
- `Developer(String name, String email, String phoneNumber)` — sets core fields, initializes empty skills list, sets `createdAt = now()`

**Key methods:** `addSkill(String)`, `addSkills(List<String>)` — thread-safe skill list initialization. `setSkills` is commented out.

---

#### `Project.java`

**Path:** `src/main/java/com/devconnect/DevConnect/model/Project.java`

Represents a project associated with a developer.

**Fields:**
| Field | Type | Description |
|-------|------|-------------|
| `id` | `Long` | Auto-generated project ID |
| `name` | `String` | Project name |
| `description` | `String` | Project description |
| `developerId` | `Long` | ID of the developer who owns the project |
| `skills` | `List<String>` | Skills used in the project |
| `githubURL` | `String` | GitHub repository URL |
| `liveURL` | `String` | Live/demo URL |
| `createdAt` | `LocalDateTime` | Timestamp when the project was created (auto-set) |

**Constructors:**
- `Project()` — default; sets `createdAt = now()`
- `Project(String name, String description, Long developerId)` — sets core fields, initializes empty skills list, sets `createdAt = now()`

**Key methods:** `addSkill(String)`, `addSkills(List<String>)`.

---

### 4.3 Service Layer

#### `DeveloperService.java`

**Path:** `src/main/java/com/devconnect/DevConnect/service/DeveloperService.java`

Interface defining the developer service contract:

| Method | Returns | Description |
|--------|---------|-------------|
| `getAllDevelopers()` | `List<Developer>` | Get all developers |
| `getDeveloperById(Long)` | `Developer` | Get a developer by ID |
| `getDevelopersBySkill(String)` | `List<Developer>` | Find developers by skill |
| `createDeveloper(Developer)` | `Developer` | Create a new developer |
| `getDeveloperByEmail(String)` | `Developer` | Find developer by email |
| `getDeveloperByPhone(String)` | `Developer` | Find developer by phone |

---

#### `ProjectService.java`

**Path:** `src/main/java/com/devconnect/DevConnect/service/ProjectService.java`

Interface defining the project service contract:

| Method | Returns | Description |
|--------|---------|-------------|
| `getAllProjects()` | `List<Project>` | Get all projects |
| `getProjectById(Long)` | `Project` | Get a project by ID |
| `getProjectsBySkill(String)` | `List<Project>` | Find projects by skill |
| `getAllProjectsForDeveloper(Long)` | `List<Project>` | Get all projects for a developer |
| `createProject(Project)` | `Project` | Create a new project |
| `updateProject(Long, Project)` | `Project` | Update an existing project by ID |

---

#### `DeveloperServiceImpl.java`

**Path:** `src/main/java/com/devconnect/DevConnect/service/Impl/DeveloperServiceImpl.java`

Annotated with `@Service`. In-memory implementation using:
- `ConcurrentHashMap<Long, Developer>` — thread-safe developer store
- `AtomicLong` — thread-safe auto-incrementing ID generator

**Method behaviors:**

| Method | Behavior |
|--------|----------|
| `getAllDevelopers()` | Returns a copy of all stored developers as a list |
| `getDeveloperById(Long)` | Returns the developer if found; otherwise returns an empty `new Developer()` |
| `getDevelopersBySkill(String)` | Iterates all developers and returns those whose skills contain the given skill |
| `createDeveloper(Developer)` | Checks for duplicate email/phone (but both lookup methods always return `null`, so the check never triggers). Assigns an ID, force-adds hardcoded skills (`JavaScript`, `Python`, `Numpy`, plus `React` and `Java` if ID > 3), stores and returns the developer |
| `getDeveloperByEmail(String)` | Always returns `null` (not implemented) |
| `getDeveloperByPhone(String)` | Always returns `null` (not implemented) |

**Warning:** All data is lost when the server restarts.

---

#### `ProjectServiceImpl.java`

**Path:** `src/main/java/com/devconnect/DevConnect/service/Impl/ProjectServiceImpl.java`

Annotated with `@Service`. In-memory implementation using:
- `ConcurrentHashMap<Long, Project>` — thread-safe project store
- `AtomicLong` — thread-safe auto-incrementing ID generator

**Method behaviors:**

| Method | Behavior |
|--------|----------|
| `getAllProjects()` | Returns a copy of all stored projects as a list |
| `getProjectById(Long)` | Returns the project if found; otherwise returns an empty `new Project()` |
| `getProjectsBySkill(String)` | Iterates all projects and returns those whose skills contain the given skill (null-safe) |
| `getAllProjectsForDeveloper(Long)` | Iterates all projects and returns those matching the given `developerId` |
| `createProject(Project)` | Assigns an auto-incremented ID, stores the project, returns it |
| `updateProject(Long, Project)` | If the project ID exists, sets the ID on the incoming project, stores it, and returns it. If not found, returns an empty `new Project()` |

**Warning:** All data is lost when the server restarts.

---

### 4.4 Controller Layer

#### `HealthController.java`

**Path:** `src/main/java/com/devconnect/DevConnect/controller/HealthController.java`

Annotated with `@RestController`. Provides health-check endpoints.

| Endpoint | Method | Returns | Description |
|----------|--------|---------|-------------|
| `/health` | GET | `String` (plain text) | `"DevConnect Application is LIVE and HEALTHY!!!"` |
| `/api/v1/status` | GET | `Map<String, Object>` | JSON with Status, Application, Version, DateTime |

---

#### `DeveloperController.java`

**Path:** `src/main/java/com/devconnect/DevConnect/controller/DeveloperController.java`

Annotated with `@RestController` and `@RequestMapping("/api/v1/developers")`.

| Endpoint | Method | Returns | Description |
|----------|--------|---------|-------------|
| `/api/v1/developers` | GET | `List<Developer>` | Get all developers |
| `/api/v1/developers/{id}` | GET | `Developer` | Get a developer by ID |
| `/api/v1/developers/search` | GET | `List<Developer>` | Find developers by skill (query param `skill`; `name` and `count` params are accepted but ignored) |
| `/api/v1/developers` | POST | `ResponseEntity<Developer>` | Create a developer. Returns 201 Created on success, 409 Conflict if email/phone already exists (note: duplicate check never triggers because lookup methods return `null`) |

---

#### `ProjectController.java`

**Path:** `src/main/java/com/devconnect/DevConnect/controller/ProjectController.java`

Annotated with `@RestController` and `@RequestMapping("/api/v1/projects")`.

| Endpoint | Method | Returns | Description |
|----------|--------|---------|-------------|
| `/api/v1/projects` | GET | `List<Project>` | Get all projects |
| `/api/v1/projects/{id}` | GET | `Project` | Get a project by ID |
| `/api/v1/projects/search` | GET | `List<Project>` | Find projects by skill (query param `skill`) |
| `/api/v1/projects/developer/{developerId}` | GET | `List<Project>` | Get all projects for a specific developer |
| `/api/v1/projects` | POST | `ResponseEntity<Project>` | Create a project. Returns 201 Created |
| `/api/v1/projects/{id}` | PUT | `ResponseEntity<Project>` | Update a project by ID. Returns 200 OK |

---

## 5. API Summary

### Health Endpoints

| Method | URL | Response |
|--------|-----|----------|
| GET | `/health` | `"DevConnect Application is LIVE and HEALTHY!!!"` |
| GET | `/api/v1/status` | `{ "Status": "Live and Healthy", "Application : ": "DevConnect", "Version : ": "1.0.0", "DateTime": "<timestamp>" }` |

### Developer Endpoints

| Method | URL | Request Body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/developers` | — | `List<Developer>` |
| GET | `/api/v1/developers/{id}` | — | `Developer` |
| GET | `/api/v1/developers/search?skill=...` | — | `List<Developer>` |
| POST | `/api/v1/developers` | `Developer` JSON | `ResponseEntity<Developer>` (201 Created or 409 Conflict) |

### Project Endpoints

| Method | URL | Request Body | Response |
|--------|-----|--------------|----------|
| GET | `/api/v1/projects` | — | `List<Project>` |
| GET | `/api/v1/projects/{id}` | — | `Project` |
| GET | `/api/v1/projects/search?skill=...` | — | `List<Project>` |
| GET | `/api/v1/projects/developer/{developerId}` | — | `List<Project>` |
| POST | `/api/v1/projects` | `Project` JSON | `ResponseEntity<Project>` (201 Created) |
| PUT | `/api/v1/projects/{id}` | `Project` JSON | `ResponseEntity<Project>` (200 OK) |

---

## 6. Example Request/Response

### Create a Developer

**Request:**
```http
POST /api/v1/developers
Content-Type: application/json

{
  "name": "Alice Smith",
  "email": "alice@example.com",
  "phoneNumber": "+1234567890"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "Alice Smith",
  "email": "alice@example.com",
  "phoneNumber": "+1234567890",
  "bio": null,
  "skills": ["JavaScript", "Python", "Numpy"],
  "linkedInURL": null,
  "gitHubURL": null,
  "createdAt": "2026-12-01T11:55:00"
}
```

### Create a Project

**Request:**
```http
POST /api/v1/projects
Content-Type: application/json

{
  "name": "E-Commerce Platform",
  "description": "A full-stack shopping site",
  "developerId": 1,
  "skills": ["Java", "Spring Boot", "React"]
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "name": "E-Commerce Platform",
  "description": "A full-stack shopping site",
  "developerId": 1,
  "skills": ["Java", "Spring Boot", "React"],
  "githubURL": null,
  "liveURL": null,
  "createdAt": "2026-12-01T11:55:00"
}
```

---

## 7. Known Issues & Limitations

1. **Duplicate detection is broken** — `DeveloperServiceImpl.getDeveloperByEmail()` and `getDeveloperByPhone()` always return `null`, so the conflict check in `createDeveloper()` never fires. Duplicate developers can be created.
2. **Unused search parameters** — `DeveloperController.getDeveloperBySkill()` accepts `name` and `count` query parameters but ignores both.
3. **Hardcoded skills on create** — New developers are force-assigned `JavaScript`, `Python`, `Numpy` (plus `React` and `Java` if ID > 3), regardless of input.
4. **No persistence** — Both services use in-memory `ConcurrentHashMap`; all data is lost on server restart. No database (JPA/H2/MySQL) is configured.
5. **Empty entity on not-found** — `getDeveloperById` and `getProjectById` return an empty `new Developer()` / `new Project()` instead of `null` or a 404 response.
6. **`setSkills` is commented out** in `Developer.java` — skills can only be added via `addSkill()` / `addSkills()`.

---

## 8. Build & Run

### Compile
```bash
./mvnw compile
```

### Run the application
```bash
./mvnw spring-boot:run
```
Or run the JAR:
```bash
./mvnw package
java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
```

### Run tests
```bash
./mvnw test
```

The application starts an embedded Tomcat server (default port 8080).

---

## 9. Test Coverage

**Path:** `src/test/java/com/devconnect/DevConnect/DevConnectApplicationTests.java`

Contains a single test `contextLoads()` annotated with `@Test` inside a `@SpringBootTest` class. It verifies that the Spring application context starts without errors. No business logic is tested.

---

## 10. Dependencies (`pom.xml`)

| Dependency | Scope | Purpose |
|------------|-------|---------|
| `spring-boot-starter-webmvc` | compile | Web + REST support (Spring MVC) |
| `spring-boot-starter-webmvc-test` | test | Testing support for web layer |
| `spring-boot-maven-plugin` | build | Executable JAR packaging |

No database or persistence dependencies are included.
