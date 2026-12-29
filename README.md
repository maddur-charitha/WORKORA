# Workora

Workora is a full-stack workforce matching platform designed
to connect workers seeking temporary and part-time employment
with employers requiring flexible staffing.

## Features

### Worker Module
- User registration and authentication
- Worker profile management
- Job search and browsing
- Job applications
- Application status tracking
- Job reporting

### Employer Module
- Employer registration and authentication
- Job posting and management
- Applicant review
- Candidate shortlisting and hiring
- Worker recommendations

### Admin Module
- Restricted administrator access
- Platform overview
- User account management
- Account suspension and restoration
- Job moderation
- Report management

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React.js, JavaScript, HTML, CSS, Vite |
| Backend | Java 21, Spring Boot 4.2.1 |
| Database | MySQL |
| ORM | Hibernate, Spring Data JPA |
| Security | Spring Security, BCrypt |
| Communication | REST APIs, JSON |
| Build Tools | Maven, npm |
| Version Control | Git, GitHub |

## System Architecture

React Frontend
    |
    | REST APIs / JSON
    v
Spring Boot Controllers
    |
    v
Service Layer
    |
    v
Repository Layer
    |
    v
MySQL Database

## Matching Algorithm

Workora uses a rule-based weighted matching algorithm.

- Skills matching: 65%
- Location matching: 20%
- Availability matching: 15%

Match Score = 0.65S + 0.20L + 0.15A

Workers are ranked according to their matching scores.

## Security

- BCrypt password hashing
- Bearer token authentication
- Role-based access control
- Resource ownership validation
- Restricted administrator provisioning
- Input validation
- Token revocation

The current token implementation uses expiring,
server-managed in-memory sessions.

## Database Tables

- users
- worker_profiles
- jobs
- job_applications
- reports

## Project Structure

workora/
├── frontend/
├── backend/
├── documentation/
├── .gitignore
└── README.md

## Installation and Setup

### Prerequisites

- Java 21
- Node.js and npm
- MySQL
- Git

### Database Setup

Create a MySQL database named workora.

```sql
CREATE DATABASE workora;
```

### Backend Setup

```powershell
cd backend
$env:DB_PASSWORD = Read-Host "Enter MySQL password"
.\mvnw.cmd spring-boot:run
```

The backend runs on http://localhost:8080.

### Frontend Setup

```powershell
cd frontend
npm install
```

Create frontend/.env.local with:

```properties
VITE_API_MODE=api
VITE_API_BASE_URL=http://localhost:8080/api
```

Run:

```powershell
npm run dev
```

The frontend runs on http://localhost:3000.

### Administrator Setup

On first startup, provide WORKORA_ADMIN_EMAIL and
WORKORA_ADMIN_PASSWORD as backend environment variables.

Administrator passwords must be at least 12 characters
and no more than 72 UTF-8 bytes.

Public administrator registration is disabled.

The restricted administrator login route is:

http://localhost:3000/#/admin/login

## API Documentation

See frontend/API_CONTRACT.md for the API contract.

## Testing

- Registration and login testing
- Worker and employer workflow testing
- Job matching verification
- Database integration testing
- Role-based authorization testing
- Admin and report management testing

## Future Improvements

- Cloud deployment
- Persistent authentication sessions
- Email notifications
- Pagination
- Geographic distance-based matching
- Administrative audit logs
- Expanded automated integration testing

## Developer

Maddur Charitha Reddy

B.Tech - Computer Science and Engineering (Data Science)

Malla Reddy University