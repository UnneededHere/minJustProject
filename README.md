# HMCTS Caseworker Task Management System

A task management system for HMCTS caseworkers to efficiently track and manage their work. Built with a Spring Boot backend API and an Express/Nunjucks frontend using GOV.UK design patterns.

## Project Overview

This system allows caseworkers to:
- Create tasks with title, optional description, status, and due date/time
- View all tasks in a list with status indicators
- View individual task details
- Update task status (To do → In progress → Completed)
- Delete tasks with confirmation

## Architecture

```
┌─────────────────────────────────────┐
│         Frontend (Port 3100)        │
│   Express + Nunjucks + GOV.UK DS    │
└─────────────────┬───────────────────┘
                  │ HTTP/JSON
                  ▼
┌─────────────────────────────────────┐
│         Backend (Port 4000)         │
│     Spring Boot REST API            │
│     In-memory ConcurrentHashMap     │
└─────────────────────────────────────┘
```

## Design Decisions

### Backend

| Decision | Rationale |
|----------|-----------|
| **In-memory storage** | The requirements specified a "dev test" without database configuration. ConcurrentHashMap provides thread-safe storage suitable for demonstration. For production, this would be replaced with JPA/PostgreSQL. |
| **Separate Service layer** | Following Spring best practices, business logic is in `TaskService`, keeping the controller thin. This makes unit testing straightforward and supports future enhancements. |
| **DTOs for requests** | `CreateTaskRequest` and `UpdateStatusRequest` prevent over-posting vulnerabilities and provide clear API contracts. |
| **Status as String** | Rather than an enum, using strings allows flexibility for future status types without requiring API changes. Validation happens at the controller level. |
| **LocalDateTime for dueDateTime** | ISO-8601 format ensures consistent date/time handling across frontend/backend. |

### Frontend

| Decision | Rationale |
|----------|-----------|
| **GOV.UK Design System** | Required for HMCTS services to ensure accessibility, consistency, and compliance with government standards. All components use `govuk-frontend` macros. |
| **Server-side rendering** | Using Nunjucks templates provides progressive enhancement and works without JavaScript, meeting accessibility requirements. |
| **PRG pattern** | All form submissions use POST followed by redirect to prevent duplicate submissions and support browser back/forward navigation. |
| **Separate pages for actions** | Edit-status and delete confirmation have dedicated pages rather than modals, ensuring accessibility and clear user journeys. |
| **Status tags with colours** | Grey (To do), Blue (In progress), Green (Completed) provide instant visual recognition following GOV.UK tag patterns. |

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/tasks` | Create a new task |
| `GET` | `/tasks` | List all tasks |
| `GET` | `/tasks/{id}` | Get task by ID |
| `PUT` | `/tasks/{id}/status` | Update task status |
| `DELETE` | `/tasks/{id}` | Delete a task |

### Example Requests

**Create Task:**
```bash
curl -X POST http://localhost:4000/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Review case evidence","description":"Check documents for case 12345","status":"TODO","dueDateTime":"2024-12-25T14:30:00"}'
```

**Update Status:**
```bash
curl -X PUT http://localhost:4000/tasks/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}'
```

## Prerequisites

- **Java 18+** (tested with OpenJDK Corretto 18.0.2)
- **Node.js 18+**
- **npm** (or yarn if available)

## Running the Application

### Backend

```bash
cd hmcts-dev-test-backend-master

# Run the application (port 4000)
./gradlew bootRun

# Run tests
./gradlew test
```

### Frontend

```bash
cd hmcts-dev-test-frontend-master

# Install dependencies
npm install

# Build assets
npx webpack --config webpack.config.js

# Run the application (port 3100)
NODE_ENV=production npx ts-node -r tsconfig-paths/register src/main/server.ts

# Or for development with auto-reload:
npm run start:dev
```

### Accessing the Application

1. Start the backend first (port 4000)
2. Start the frontend (port 3100)
3. Open http://localhost:3100 in your browser

## Project Structure

```
hmcts-dev-test-backend-master/
├── src/main/java/uk/gov/hmcts/reform/dev/
│   ├── controllers/
│   │   └── TaskController.java      # REST endpoints
│   ├── services/
│   │   └── TaskService.java         # Business logic
│   ├── models/
│   │   └── Task.java                # Task entity
│   └── dto/
│       ├── CreateTaskRequest.java   # Create request DTO
│       └── UpdateStatusRequest.java # Status update DTO
└── src/test/java/.../controllers/
    └── TaskControllerTest.java      # Unit tests

hmcts-dev-test-frontend-master/
├── src/main/
│   ├── routes/
│   │   ├── home.ts                  # Redirects to /tasks
│   │   └── tasks.ts                 # All task routes
│   └── views/tasks/
│       ├── list.njk                 # Task list table
│       ├── create.njk               # Create form
│       ├── view.njk                 # Task details
│       ├── edit-status.njk          # Status update form
│       └── delete-confirm.njk       # Delete confirmation
```

## Testing

### Backend Unit Tests
```bash
./gradlew test
```
14 tests covering all controller methods including validation and edge cases.

### Frontend Build Verification
```bash
npx webpack --config webpack.config.js
```

## Future Improvements

For production readiness, I would consider:

1. **Database persistence** - Replace in-memory storage with PostgreSQL using Spring Data JPA
2. **Authentication** - Integrate with HMCTS authentication services
3. **Task assignment** - Add user assignment and filtering by caseworker
4. **Task editing** - Full edit capability for all task fields
5. **Search and filtering** - Filter by status, due date, or keyword
6. **Pagination** - Handle large numbers of tasks
7. **Audit logging** - Track task changes for compliance

## Notes

- The build.gradle was modified to use Java 18 (originally configured for Java 21, but I just happen to have 18 installed on my device)
- Frontend uses npm instead of yarn due to environment constraints
- CORS is enabled on the backend for local development
