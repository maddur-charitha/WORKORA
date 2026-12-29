# Planned Spring Boot API contract

This contract is the proposed design for our new backend, not a claim that any existing backend already implements these endpoints. JSON request/response shapes must be verified during integration. The adapter lives in src/services/api.js. Base URL: http://localhost:8080/api.

## Authentication and roles

POST /auth/register — {fullName,email,phone,password,role,companyName?,companySize?}
POST /auth/login — {email,password,role}
Both return {success,user,token,message?}. The user contains id,fullName,email,phone,role,companyName?,companySize?,status. Never return a user's password or password hash. Worker and employer are the only accepted public registration roles; provisioning an administrator is a separate trusted operation.

Backend must hash passwords, validate tokens, deny unauthorized requests (401/403), derive identity and role from the verified principal, enforce ownership on every operation and validate DTOs. Configure explicit CORS for the frontend origin. Decide secure token transport before production; the current sessionStorage adapter is an integration placeholder.

## Worker profiles

GET /worker-profiles/{userId} — WorkerProfile
POST /worker-profiles — upsert only the authenticated user's profile.
Fields: id,userId,fullName,title,skills (comma-separated text),experience,availability,location,hourlyRate (INR),bio. The server derives userId and fullName.

## Jobs

GET /jobs — open Job[]
GET /jobs/{id} — Job (404 when missing)
GET /jobs/employer/{employerId} — own Job[]
POST /jobs — create Job, deriving employer identity from authentication
PUT /jobs/{id} — update own job
PATCH /jobs/{id}/status — {status:"CLOSED"}

Job fields: id,employerId,employerName,title,category,description,location,jobType,hourlyRate,duration,shifts,requiredSkills,status,createdAt. Job types: Part-time, Temporary, Single shift, Contract. Status: OPEN, CLOSED (later FILLED if needed).

## Applications

POST /applications — {jobId,coverNote}. Derive workerId from authentication; reject duplicate applications and closed jobs.
GET /applications/worker/{workerId} — own Application[]
GET /applications/employer/{employerId} — applications on own listings
PATCH /applications/{id}/status — {status}
Application fields: id,jobId,workerId,workerName,employerId,jobTitle,status,coverNote,appliedAt. Allowed statuses: APPLIED, UNDER_REVIEW, SHORTLISTED, HIRED, REJECTED.

## Matching

GET /matching/job/{jobId} — [{worker:WorkerProfile,score,matching:string[],missing:string[]}].
The UI demo uses exact comma-delimited skill overlap (65%), location match (20%) and shift availability (15%). This is a rule-based score, not machine learning. Implement a single server-side algorithm when backend is ready.

## Reporting and administration

POST /reports — {jobId,description}; authenticated worker only.
GET /admin/overview — {users,profiles,jobs,applications,reports}; admin only; response must exclude credentials.
PATCH /admin/users/{id}/status — {status:"ACTIVE"|"SUSPENDED"}; prevent modification of administrators; invalidate suspended users' access.
PATCH /admin/jobs/{id}/status — {status:"OPEN"|"CLOSED"}
PATCH /admin/reports/{id}/resolve — resolve a report.
Report fields: id,jobId,reporterId,subject,description,status,createdAt.
Report statuses: OPEN, RESOLVED.

## Validation and storage

MySQL entities: users, worker_profiles, jobs, job_applications, reports. Use foreign keys, a unique email constraint, a unique worker profile per user, and a unique (worker_id,job_id) application constraint. Validate positive hourly pay and bounded text. Use consistent error responses {message} and appropriate HTTP status codes. Add pagination before scaling. Use transactions for multi-step operations and server-side authorization, not frontend route guards alone.
