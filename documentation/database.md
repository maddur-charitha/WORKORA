# Database Design

Workora uses MySQL with five primary tables.

```mermaid
erDiagram
    USERS ||--o| WORKER_PROFILES : has
    USERS ||--o{ JOBS : posts
    USERS ||--o{ JOB_APPLICATIONS : submits
    JOBS ||--o{ JOB_APPLICATIONS : receives
    USERS ||--o{ REPORTS : submits
    JOBS ||--o{ REPORTS : receives
```

## Tables

1. users - Stores worker, employer and administrator accounts.
2. worker_profiles - Stores worker skills and availability.
3. jobs - Stores employer job listings.
4. job_applications - Stores applications and hiring status.
5. reports - Stores job reports and resolution status.

## Constraints

- Unique user email.
- One worker profile per worker.
- Foreign key relationships.
- Unique worker and job combination in applications.