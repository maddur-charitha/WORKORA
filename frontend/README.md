# Workora — Frontend

A React single-page application for local, temporary and part-time work. Designed with warm ivory, forest green, terracotta, editorial serif typography and list-based navigation.

## Run on Windows (VS Code terminal)

Extract the ZIP into the Workora root so the folder is named `frontend`. Back up any existing frontend before replacing it.

```powershell
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally http://localhost:3000). Use Node 18+ (Node 22 recommended).

```powershell
npm run build
npm run preview
```

## Current mode: frontend demonstration only

The default mode uses localStorage for **demo data** and sessionStorage for the demo session. No Java backend or MySQL connection exists yet. Use invented names, emails and passwords only. The local demo verifier is not secure production authentication. Browser-side role checks are for UI testing, not access control. Never deploy demo mode publicly.

| Role | Demo email | Password |
|---|---|---|
| Worker | worker@workora.test | demo1234 |
| Employer | employer@workora.test | demo1234 |
| Admin | admin@workora.test | demo1234 |

The admin test sign-in is at http://localhost:3000/#/admin/login. There is no public admin registration or admin link in public navigation. In production, administrator provisioning and authorization must happen on the Spring Boot server.

## Route inventory

- Public: `/`, `/jobs`, `/jobs/:id`, `/employers`, `/login`, `/register`
- Worker: `/worker`, `/worker/jobs`, `/worker/profile`, `/worker/applications`
- Employer: `/employer`, `/employer/jobs`, `/employer/post`, `/employer/edit/:id`, `/employer/applications`, `/employer/matches`
- Admin: `/admin/login`, `/admin`, `/admin/users`, `/admin/jobs`, `/admin/reports`

The hash router is implemented in App.jsx so static hosting does not need route rewrites. React renders the pages from the single index.html entry point; separate register.html/login.html documents are not needed.

## Source map

- `src/main.jsx` — React entry point
- `src/App.jsx` — route selection and role-aware navigation
- `src/pages/Public.jsx` — landing, employer introduction, auth, job search/detail
- `src/pages/Portals.jsx` — worker, employer and administrator workflows
- `src/components/ui.jsx` — reusable form fields, links, tables, status and data loading
- `src/styles.css` — site-wide design and responsive rules
- `src/services/demoData.js` — synthetic Hyderabad sample data and enumerations
- `src/services/api.js` — explicit demo and future HTTP adapters
- `API_CONTRACT.md` — proposed DTOs and endpoints for the Spring Boot implementation

## Next milestone: backend connection

Copy .env.example to .env.local when configuring the API. Set VITE_API_MODE=api only after implementing the backend contract; this mode intentionally does not fall back to demo data when a request fails. It is not yet tested with a live backend. Match the server's actual DTO names and URLs to the adapter during integration. See API_CONTRACT.md.
