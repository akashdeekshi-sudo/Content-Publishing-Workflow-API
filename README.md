Content Publishing Workflow System (FSD-28)

A modern, role-based editorial dashboard for managing the complete content publishing lifecycle. Built with React 19, Vite, React Router, Axios, and Lucide React, integrated with a secure Spring Boot REST API and MongoDB Atlas.

🔗 Project Links
Resource	URL
Live Frontend (Vercel)	https://content-publishing-workflow-frontend.vercel.app
Live Backend API (Render)	https://content-publishing-workflow-api.onrender.com
Frontend Repository	GitHub - Frontend
Backend Repository	GitHub - Backend
🛠️ Technology Stack
Frontend
React 19
Vite
React Router
Axios
Lucide React
Backend
Java 21
Spring Boot 3.5.7
Spring Security
JWT Authentication (jjwt 0.12.6)
BCrypt Password Hashing
Spring Data MongoDB
Database & Deployment
MongoDB Atlas
Vercel – Frontend Hosting
Render – Backend Hosting
📌 Application Overview

The Content Publishing Workflow System is a full-stack application that provides a structured editorial workflow with role-based access control.

The application supports two user roles:

1. AUTHOR

Authors can:

Register and log in securely.
Create new content drafts.
View their own content.
Edit content while it is in DRAFT status.
Submit content for editorial review.
Track the status of their submissions.
2. EDITOR

Editors can:

Log in to the editorial dashboard.
View all submitted content.
Review submitted content.
Publish approved content.
Reject content with a specified reason.
🔄 Content Publishing Workflow

The application follows a structured content lifecycle:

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
             PUBLISHED     REJECTED

Content Status Transitions
Current Status	Action	Next Status
DRAFT	Author creates content	DRAFT
DRAFT	Author submits content	SUBMITTED
SUBMITTED	Editor publishes content	PUBLISHED
SUBMITTED	Editor rejects content	REJECTED
🔐 Backend Integration

The frontend communicates with the Spring Boot backend through REST APIs using Axios.

The backend is responsible for:

JWT-based authentication and authorization.
Role-based access control (AUTHOR and EDITOR).
Secure password storage using BCrypt.
Content creation and management.
Editorial review and publishing.
Content lifecycle validation.
MongoDB data persistence.

Production Backend URL:

https://content-publishing-workflow-api.onrender.com

Backend API Documentation

For detailed information about API endpoints, authentication, configuration, environment variables, and local setup, refer to the backend repository:

Content Publishing Workflow API – GitHub Repository

🚀 Deployment

The application is deployed using the following services:

Component	Platform
Frontend	Vercel
Backend REST API	Render
Database	MongoDB Atlas

The frontend communicates with the deployed backend API to provide a complete full-stack application experience.

📂 Project Repositories
Project	GitHub Repository
Frontend	Content Publishing Workflow Frontend
Backend	Content Publishing Workflow API
👨‍💻 Author

Akash G

Project: Content Publishing Workflow System (FSD-28)

Content Publishing Workflow System

A secure, role-based editorial management platform designed to streamline content creation, review, and publishing.
