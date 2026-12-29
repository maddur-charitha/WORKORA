# System Architecture

Workora follows a layered full-stack architecture.

```mermaid
flowchart TD
    A[Worker] --> D[React Frontend]
    B[Employer] --> D
    C[Admin] --> D
    D <--> E[REST APIs]
    E <--> F[Spring Security]
    F <--> G[Controller Layer]
    G <--> H[Service Layer]
    H --> I[Matching Engine]
    H <--> J[Repository Layer]
    I --> J
    J <--> K[MySQL Database]
```

## Backend Layers

- Controller: Handles HTTP requests.
- Service: Implements business logic.
- Repository: Performs database operations.
- Model: Represents database entities.
- DTO: Transfers request and response data.
- Security: Handles authentication and authorization.
- Config: Manages application configuration.
- Exception: Provides consistent error handling.