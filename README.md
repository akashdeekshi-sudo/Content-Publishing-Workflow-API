Content Publishing Workflow System (FSD-28)

A modern, role-based editorial dashboard for managing the complete content publishing lifecycle. Built with React 19, Vite, React Router, Axios, and Lucide React, integrated with a secure Spring Boot REST API and MongoDB Atlas.

Project Links
Resource	Link
Live Frontend (Vercel)	https://content-publishing-workflow-frontend.vercel.app
Live Backend API (Render)	https://content-publishing-workflow-api.onrender.com
Frontend Repository	https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-Frontend
Backend Repository	https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-API
Technology Stack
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
Vercel – Frontend Deployment
Render – Backend Deployment
Application Overview

The system provides two role-based interfaces:

AUTHOR

Register and log in securely.
Create and manage content drafts.
View personal content submissions.
Edit draft content.
Submit content for editorial review.

EDITOR

Access the editorial dashboard.
View all submitted content.
Review submitted content.
Publish approved content.
Reject content with a reason.
Content Publishing Workflow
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
   +-------------------+
   |                   |
   v                   v
EDITOR              EDITOR
   |                   |
   v                   v
PUBLISHED           REJECTED

Backend Integration

The frontend communicates with the Spring Boot backend through REST APIs using Axios.

The backend handles:

JWT authentication and authorization.
Role-based access control (AUTHOR and EDITOR).
Content creation and management.
Editorial review and publishing.
Content lifecycle validation.
MongoDB data persistence.

Backend API URL:

https://content-publishing-workflow-api.onrender.com

For complete backend documentation, API endpoints, authentication details, configuration, and local setup instructions, visit:

Content Publishing Workflow API – Backend Repository

Deployment
Frontend is deployed on Vercel.
Backend REST API is deployed on Render.
MongoDB Atlas provides cloud database storage.
Repositories
Frontend: https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-Frontend
Backend: https://github.com/akashdeekshi-sudo/Content-Publishing-Workflow-API

Content Publishing Workflow System (FSD-28) – A full-stack, role-based editorial management platform designed to streamline content creation, review, and publishing.
