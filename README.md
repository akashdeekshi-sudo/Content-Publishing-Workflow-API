# Content Publishing Workflow API (FSD-28)

Backend REST API for the **Content Publishing Workflow System**, built with **Java 21**, **Spring Boot 3.5.7**, **Spring Security**, **JWT (`jjwt 0.12.6`)**, and **MongoDB**.

## Features & Workflow

- **JWT Authentication & BCrypt Password Hashing**: Public registration and login endpoints issue signed JWTs; passwords are stored as BCrypt hashes.
- **Role-Based Access Control (`AUTHOR`, `EDITOR`)**: All non-auth endpoints require a valid Bearer JWT and enforce role permissions in Spring Security and the service layer.
- **Content Lifecycle**:
  - `DRAFT` → Author creates and edits drafts (`POST /api/author/contents`, `PUT /api/author/contents/{id}`)
  - `DRAFT` → Author submits for review (`POST /api/author/contents/{id}/submit`) → `SUBMITTED`
  - `SUBMITTED` → Editor publishes (`POST /api/editor/contents/{id}/publish`) → `PUBLISHED`
  - `SUBMITTED` → Editor rejects with reason (`POST /api/editor/contents/{id}/reject`) → `REJECTED`
- **Published Content Immutability**: Any edit attempt (`PUT /api/author/contents/{id}`) on `PUBLISHED` content (or non-draft content) is rejected with `409 Conflict`.

> **Security Note on Registration:** Public `POST /api/auth/register` accepts `"role": "AUTHOR"` or `"role": "EDITOR"` for evaluation and demo convenience. For a production deployment, `EDITOR` accounts should be provisioned via a trusted admin/seeding workflow instead of open self-registration.

## API Endpoints

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register a new `AUTHOR` or `EDITOR` |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT |
| `POST` | `/api/author/contents` | `AUTHOR` | Create a new `DRAFT` |
| `GET` | `/api/author/contents/my` | `AUTHOR` | List the authenticated author's content |
| `GET` | `/api/author/contents/{id}` | `AUTHOR` (owner) | Get one owned content item |
| `PUT` | `/api/author/contents/{id}` | `AUTHOR` (owner) | Edit a `DRAFT` (returns `409` if `PUBLISHED` or non-draft) |
| `POST` | `/api/author/contents/{id}/submit` | `AUTHOR` (owner) | Submit a `DRAFT` for editorial review |
| `GET` | `/api/editor/submissions` | `EDITOR` | List content in `SUBMITTED` status |
| `POST` | `/api/editor/contents/{id}/publish` | `EDITOR` | Publish `SUBMITTED` content |
| `POST` | `/api/editor/contents/{id}/reject` | `EDITOR` | Reject `SUBMITTED` content with a `reason` |

## Configuration

Sensitive configuration is read from environment variables (or an optional gitignored `.env` file in `Content-Publishing-Workflow-API/`) in `Content-Publishing-Workflow-API/src/main/resources/application.properties`:

- `MONGODB_URI` (required): MongoDB connection string (e.g., MongoDB Atlas URI or local MongoDB URI)
- `JWT_SECRET` (required): Signing secret (minimum 16 characters; 32+ characters recommended)
- `PORT` (optional, default `8080`): HTTP server port

For local development without exporting shell variables each time, copy `.env.example` to `.env` inside `Content-Publishing-Workflow-API/` (`.env` is gitignored and never committed).

## Build, Test, and Run (PowerShell)

```powershell
cd Content-Publishing-Workflow-API

# Run automated tests (requires MongoDB on localhost:27017 or MONGODB_URI set)
mvn clean test

# Build executable JAR
mvn clean package

# Run locally
$env:MONGODB_URI="mongodb+srv://<username>:<password>@<cluster>/content_workflow"
$env:JWT_SECRET="replace-with-a-long-random-secret-value"
java -jar target/Content-Publishing-Workflow-API-0.0.1-SNAPSHOT.jar
```
