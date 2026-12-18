Content Publishing Workflow API (FSD-28)

A role-based Content Publishing Workflow REST API built using Java 21, Spring Boot 3.5.7, Spring Security, JWT Authentication, and MongoDB Atlas.

This backend powers the Content Publishing Workflow System, enabling Authors to create and submit content for review while Editors can review, publish, or reject submitted content through a secure role-based workflow.

Project Links
Resource	Link
Live Backend API (Render)	https://content-publishing-workflow-api.onrender.com
Live Frontend (Vercel)	https://content-publishing-workflow-frontend.vercel.app
Backend Repository	https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-API
Frontend Repository	https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-Frontend
Technology Stack
Backend
Java 21
Spring Boot 3.5.7
Spring Security
Spring Data MongoDB
JWT Authentication (jjwt 0.12.6)
BCrypt Password Hashing
Maven
Database & Deployment
MongoDB Atlas
Render (Backend Deployment)
Vercel (Frontend Deployment)
Frontend Integration

The backend REST API is integrated with a modern, role-based editorial dashboard built using:

React 19
Vite
React Router
Axios
Lucide React
Key Features
1. JWT Authentication & Authorization
Public user registration and login endpoints.
Secure authentication using JSON Web Tokens (JWT).
Passwords are securely stored using BCrypt hashing.
JWT-based authentication for protected API endpoints.
Role-based access control for AUTHOR and EDITOR roles.
Bearer token validation through Spring Security.
2. Role-Based Access Control

The application supports two user roles:

AUTHOR

Register and log in.
Create new content drafts.
View their own content.
Edit draft content.
Submit drafts for editorial review.

EDITOR

Log in to the editorial dashboard.
View all submitted content.
Publish submitted content.
Reject submitted content with a reason.
3. Content Publishing Workflow

The application implements a structured content lifecycle:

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
          +-----+-----+
          |           |
          v           v
       EDITOR       EDITOR
          |           |
          v           v
       PUBLISH      REJECT
          |           |
          v           v
      PUBLISHED    REJECTED


Workflow Transitions

Current Status	Action	Next Status
DRAFT	Author creates content	DRAFT
DRAFT	Author submits content	SUBMITTED
SUBMITTED	Editor publishes	PUBLISHED
SUBMITTED	Editor rejects	REJECTED
4. Published Content Immutability
Authors can edit only their own DRAFT content.
Editing SUBMITTED or PUBLISHED content is not allowed.
Attempts to edit content outside the DRAFT state return 409 Conflict.
Ownership validation prevents authors from modifying other users' content.
5. Security
BCrypt password hashing.
JWT-based stateless authentication.
Spring Security authorization.
Role-based endpoint protection.
Author ownership validation.
Environment-based secret management.
API Endpoints
Authentication APIs
Method	Endpoint	Access	Description
POST	/api/auth/register	Public	Register a new user
POST	/api/auth/login	Public	Authenticate and receive JWT
Author APIs
Method	Endpoint	Access	Description
POST	/api/author/contents	AUTHOR	Create a new content draft
GET	/api/author/contents/my	AUTHOR	Get authenticated author's content
GET	/api/author/contents/{id}	AUTHOR (Owner)	Get a specific owned content item
PUT	/api/author/contents/{id}	AUTHOR (Owner)	Edit draft content
POST	/api/author/contents/{id}/submit	AUTHOR (Owner)	Submit content for editorial review
Editor APIs
Method	Endpoint	Access	Description
GET	/api/editor/submissions	EDITOR	View all submitted content
POST	/api/editor/contents/{id}/publish	EDITOR	Publish submitted content
POST	/api/editor/contents/{id}/reject	EDITOR	Reject submitted content with a reason

Note: All non-authentication endpoints require a valid JWT Bearer token and appropriate role permissions.

Authentication

Protected API requests must include the JWT access token in the Authorization header.

http
Authorization: Bearer <your-jwt-token>

Registration Example

POST /api/auth/register

json
{
  "username": "author1",
  "password": "password123",
  "role": "AUTHOR"
}

Login Example

POST /api/auth/login

json
{
  "username": "author1",
  "password": "password123"
}


Use the JWT returned by the login endpoint to access protected resources.

Security Note: Public registration currently accepts both AUTHOR and EDITOR roles for evaluation and demonstration convenience. In production, EDITOR accounts should be provisioned through a trusted administrator or account-seeding workflow instead of open self-registration.

Configuration

The application uses environment variables to manage sensitive configuration.

Configure the following properties in src/main/resources/application.properties:

Environment Variable	Required	Description
MONGODB_URI	Yes	MongoDB Atlas or local MongoDB connection string
JWT_SECRET	Yes	JWT signing secret (minimum 16 characters; 32+ recommended)
PORT	No	Application port (default: 8080)
Example Configuration
properties
spring.data.mongodb.uri=${MONGODB_URI}
server.port=${PORT:8080}


Ensure your JWT configuration also reads the signing secret from the JWT_SECRET environment variable.

Environment Setup

For local development, copy .env.example to .env inside the Content-Publishing-Workflow-API/ directory.

Example:

env
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>/content_workflow
JWT_SECRET=replace-with-a-long-random-secret-value
PORT=8080


Important:

Never commit .env files or production credentials.
Keep JWT secrets private.
Use MongoDB Atlas credentials through environment variables.
The .env file is gitignored.
Installation & Local Setup
Prerequisites

Make sure you have installed:

Java 21 or later
Apache Maven
MongoDB Atlas account or local MongoDB instance
Git
1. Clone the Repository
bash
git clone https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-API.git

2. Navigate to the Project
bash
cd Content-Publishing-Workflow-API

3. Configure Environment Variables

Set your MongoDB connection string and JWT secret.

PowerShell:

powershell
$env:MONGODB_URI="mongodb+srv://<username>:<password>@<cluster>/content_workflow"
$env:JWT_SECRET="replace-with-a-long-random-secret-value"
$env:PORT="8080"

4. Run Automated Tests
bash
mvn clean test


Tests require MongoDB running locally on port 27017 or a configured MONGODB_URI.

5. Build the Application
bash
mvn clean package

6. Run the Application
bash
mvn spring-boot:run


Alternatively, run the generated executable JAR from the target directory:

bash
java -jar target/Content-Publishing-Workflow-API-0.0.1.jar


The application will be available at:

text
http://localhost:8080

Deployment

The backend REST API is deployed on Render, with MongoDB Atlas used for database storage.

Production Backend URL:

https://content-publishing-workflow-api.onrender.com

The React frontend is deployed separately on Vercel and communicates with the backend through REST API requests using Axios.

Production Frontend URL:

https://content-publishing-workflow-frontend.vercel.app

For deployment, configure the required environment variables in the Render dashboard:

MONGODB_URI
JWT_SECRET
PORT (if required by the deployment environment)
Error Handling & Business Rules
HTTP Status	Meaning
200 OK	Request completed successfully
201 Created	Resource created successfully
400 Bad Request	Invalid request or business rule violation
401 Unauthorized	Missing or invalid authentication
403 Forbidden	Insufficient role permissions
404 Not Found	Requested resource not found
409 Conflict	Invalid content state transition or editing restricted content

The API enforces business rules at both the security and service layers to maintain content ownership, authorization, and workflow consistency.

Full-Stack Project Structure

The system consists of two independently maintained repositories:

Backend: Content Publishing Workflow API

Java 21
Spring Boot
Spring Security
JWT
MongoDB Atlas
REST APIs

Frontend: Content Publishing Workflow Dashboard

React 19
Vite
React Router
Axios
Lucide React
Role-based editorial dashboard
Author

Akash Deekshi

Project: Content Publishing Workflow System (FSD-28)

Backend Repository: https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-API
Frontend Repository: https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-Frontend

Content Publishing Workflow API – A secure, role-based content management and editorial publishing system powered by Spring Boot and MongoDB.
