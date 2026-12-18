Content Publishing Workflow API (FSD-28)

A secure, role-based REST API for the Content Publishing Workflow System, built using Java 21, Spring Boot 3.5.7, Spring Security, JWT Authentication, and MongoDB Atlas.

The application provides a structured content publishing workflow where Authors can create and submit content for review, while Editors can review, publish, or reject submitted content through role-based access control.

🔗 Project Links
Resource	Link
Live Backend API (Render)	Content Publishing Workflow API
Live Frontend (Vercel)	Content Publishing Workflow Dashboard
Backend Repository	GitHub - Backend
Frontend Repository	GitHub - Frontend
🛠️ Technology Stack
Backend Technologies
Java: 21
Spring Boot: 3.5.7
Spring Security: Authentication and Authorization
JWT: jjwt 0.12.6
Password Hashing: BCrypt
Spring Data MongoDB: Database integration
Build Tool: Apache Maven
Database and Deployment
Database: MongoDB Atlas
Backend Hosting: Render
Frontend Hosting: Vercel
Frontend Integration

The backend REST API is integrated with a modern editorial dashboard built using:

React 19
Vite
React Router
Axios
Lucide React
✨ Key Features
1. JWT Authentication
Public user registration and login endpoints.
Secure authentication using JSON Web Tokens (JWT).
Passwords are stored using BCrypt hashing.
JWT validation for protected API endpoints.
Bearer token-based authentication.
2. Role-Based Access Control

The application supports two user roles:

AUTHOR

Register and log in.
Create new content drafts.
View their own content.
Edit content in DRAFT status.
Submit content for editorial review.

EDITOR

Log in to the editorial dashboard.
View all submitted content.
Review submitted content.
Publish approved content.
Reject submitted content with a reason.
3. Content Publishing Workflow

The application implements a structured content lifecycle.

text
                   AUTHOR
                      |
                      v
               Create Content
                      |
                      v
                    DRAFT
                      |
                      v
              Submit for Review
                      |
                      v
                  SUBMITTED
                      |
               +------+------+
               |             |
               v             v
             EDITOR        EDITOR
               |             |
               v             v
           PUBLISHED      REJECTED

Content Status Transitions
Current Status	Action	Next Status
DRAFT	Author creates content	DRAFT
DRAFT	Author submits for review	SUBMITTED
SUBMITTED	Editor publishes content	PUBLISHED
SUBMITTED	Editor rejects content	REJECTED
4. Published Content Immutability
Authors can edit only their own DRAFT content.
Editing SUBMITTED content is not permitted.
PUBLISHED content cannot be modified.
Attempts to edit non-draft content return 409 Conflict.
Ownership validation prevents authors from modifying other users' content.
5. Security and Authorization
Spring Security integration.
JWT-based stateless authentication.
BCrypt password hashing.
Role-based endpoint authorization.
Author ownership validation.
Environment-based secret management.
📡 API Endpoints

All protected endpoints require a valid JWT Bearer token.

Authentication APIs
HTTP Method	Endpoint	Access	Description
POST	/api/auth/register	Public	Register a new AUTHOR or EDITOR
POST	/api/auth/login	Public	Authenticate and receive a JWT
Author APIs
HTTP Method	Endpoint	Access	Description
POST	/api/author/contents	AUTHOR	Create a new content draft
GET	/api/author/contents/my	AUTHOR	Get authenticated author's content
GET	/api/author/contents/{id}	AUTHOR (Owner)	Get a specific owned content item
PUT	/api/author/contents/{id}	AUTHOR (Owner)	Edit draft content
POST	/api/author/contents/{id}/submit	AUTHOR (Owner)	Submit content for editorial review
Editor APIs
HTTP Method	Endpoint	Access	Description
GET	/api/editor/submissions	EDITOR	View all submitted content
POST	/api/editor/contents/{id}/publish	EDITOR	Publish submitted content
POST	/api/editor/contents/{id}/reject	EDITOR	Reject submitted content with a reason
🔐 Authentication

The application uses JWT authentication to secure protected API endpoints.

After successfully logging in, include the returned JWT in the Authorization header of subsequent requests.

Authorization Header
http
Authorization: Bearer <your-jwt-token>

1. User Registration

Endpoint: POST /api/auth/register

Request Body:

json
{
    "username": "author1",
    "password": "password123",
    "role": "AUTHOR"
}


Supported roles:

AUTHOR
EDITOR
2. User Login

Endpoint: POST /api/auth/login

Request Body:

json
{
    "username": "author1",
    "password": "password123"
}


Use the JWT returned by the login endpoint to access protected resources.

Security Note

Public registration currently accepts both AUTHOR and EDITOR roles for evaluation and demonstration convenience.

For production deployments, EDITOR accounts should be provisioned through a trusted administrator or account-seeding workflow instead of open self-registration.

⚙️ Configuration

The application uses environment variables to manage sensitive configuration.

The following variables must be configured:

Environment Variable	Required	Description
MONGODB_URI	Yes	MongoDB Atlas or local MongoDB connection string
JWT_SECRET	Yes	JWT signing secret (minimum 16 characters; 32+ recommended)
PORT	No	Application port (default: 8080)
Application Properties

Configure the required properties in:

src/main/resources/application.properties

Example:

properties
spring.data.mongodb.uri=${MONGODB_URI}
server.port=${PORT:8080}


Ensure your JWT configuration also reads the signing secret from the JWT_SECRET environment variable.

Environment Variables Setup

For local development, copy .env.example to .env inside the Content-Publishing-Workflow-API/ directory.

Example .env file:

env
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>/content_workflow

JWT_SECRET=replace-with-a-long-random-secret-value

PORT=8080


Important:

Never commit .env files or production credentials.
Keep your JWT signing secret private.
Use environment variables for sensitive configuration.
The .env file is gitignored and should never be pushed to GitHub.
🚀 Installation and Local Setup
Prerequisites

Make sure the following tools are installed:

Java 21 or later
Apache Maven
MongoDB Atlas account or local MongoDB instance
Git
Step 1: Clone the Repository
bash
git clone https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-API.git

Step 2: Navigate to the Project Directory
bash
cd Content-Publishing-Workflow-API

Step 3: Configure Environment Variables

Set your MongoDB connection string and JWT secret.

PowerShell:

powershell
$env:MONGODB_URI="mongodb+srv://<username>:<password>@<cluster>/content_workflow"

$env:JWT_SECRET="replace-with-a-long-random-secret-value"

$env:PORT="8080"

Step 4: Run Automated Tests
bash
mvn clean test


Note: Tests require MongoDB running locally on port 27017 or a configured MONGODB_URI.

Step 5: Build the Application
bash
mvn clean package

Step 6: Run the Application

Using Maven:

bash
mvn spring-boot:run


Alternatively, run the generated executable JAR:

bash
java -jar target/Content-Publishing-Workflow-API-0.0.1.jar


The application will be available at:

text
http://localhost:8080

☁️ Deployment

The backend REST API is deployed on Render, with MongoDB Atlas used for cloud database storage.

Production Backend

https://content-publishing-workflow-api.onrender.com

Deployment Configuration

Configure the following environment variables in the Render dashboard:

MONGODB_URI
JWT_SECRET
PORT (if required by the deployment environment)

The deployed backend communicates with the React frontend hosted on Vercel through REST API requests.

Live Frontend

https://content-publishing-workflow-frontend.vercel.app

⚠️ HTTP Status Codes and Error Handling
HTTP Status	Description
200 OK	Request completed successfully
201 Created	Resource created successfully
400 Bad Request	Invalid request or business rule violation
401 Unauthorized	Missing or invalid authentication
403 Forbidden	Insufficient role permissions
404 Not Found	Requested resource not found
409 Conflict	Invalid content state transition or editing restricted content

The API enforces authentication, authorization, ownership validation, and content lifecycle rules to maintain workflow consistency and data security.

🔗 Full-Stack Project Architecture

The Content Publishing Workflow System consists of two independently maintained repositories.

Backend

Content Publishing Workflow API

Java 21
Spring Boot 3.5.7
Spring Security
JWT Authentication
MongoDB Atlas
REST API

Repository: Backend GitHub Repository

Frontend

Content Publishing Workflow Dashboard

React 19
Vite
React Router
Axios
Lucide React

Repository: Frontend GitHub Repository

👨‍💻 Author

Akash Deekshi

Project: Content Publishing Workflow System (FSD-28)

Backend: GitHub Repository
Frontend: GitHub Repository

Content Publishing Workflow API (FSD-28)

A secure, role-based content management and editorial publishing REST API powered by Java, Spring Boot, Spring Security, JWT, and MongoDB.
