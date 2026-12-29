# REST API Endpoints

Base URL: http://localhost:8080/api

| Method | Endpoint | Access |
|---|---|---|
| POST | /auth/register | Public |
| POST | /auth/login | Public |
| POST | /auth/logout | Authenticated |
| GET | /worker-profiles/{userId} | Worker |
| POST | /worker-profiles | Worker |
| GET | /jobs | Public |
| GET | /jobs/{id} | Public |
| POST | /jobs | Employer |
| GET | /jobs/employer/{employerId} | Employer |
| PUT | /jobs/{id} | Employer |
| PATCH | /jobs/{id}/status | Employer |
| POST | /applications | Worker |
| GET | /applications/worker/{workerId} | Worker |
| GET | /applications/employer/{employerId} | Employer |
| PATCH | /applications/{id}/status | Employer |
| GET | /matching/job/{jobId} | Employer |
| POST | /reports | Worker |
| GET | /admin/overview | Admin |
| PATCH | /admin/users/{id}/status | Admin |
| PATCH | /admin/jobs/{id}/status | Admin |
| PATCH | /admin/reports/{id}/resolve | Admin |

Protected endpoints require a valid Bearer token.
Resource-specific ownership checks are implemented
in the backend services.