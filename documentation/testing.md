# Testing Documentation

| Test Case | Expected Result |
|---|---|
| Worker registration | Account created |
| Employer registration | Account created |
| Valid login | Authentication successful |
| Duplicate email | HTTP 409 |
| Invalid password | HTTP 401 |
| Public admin registration | HTTP 400 |
| Unauthorized admin access | HTTP 403 |
| Worker profile update | Profile saved |
| Job posting | Job created |
| Job application | Application created |
| Duplicate application | HTTP 409 |
| Matching algorithm | Ranked match scores |
| Account suspension | Access denied |
| Report resolution | Status RESOLVED |
| Frontend build | Successful |

Testing tools:
- PowerShell REST API requests
- MySQL Workbench
- Chrome Developer Tools
- Maven tests
- Frontend service tests
- Manual end-to-end testing