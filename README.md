# Pathway - Placement Student Selection

Academic ERP use case **8.6**, prepared as an individual Enterprise Software Development mini project for **Rushirajsinh Dabhi (MT2026083)**. This project is in its own folder and does not modify the separate Hostel Room Allocation project.

> Before the demo, replace the reserved `example.com` email for the Outreach employee and Rushirajsinh's student row in `db/insert_placement.sql` with two separate Google accounts you control. Add both accounts as Google OAuth test users.

## Use case

Allow an Outreach employee to sign in and review organisation offers, the students who meet each offer's academic criteria, and students who have applied. Filter the candidate list by CGPA, specialisation, domain, application status, and search. Select or decline an eligible pending applicant for a particular offer.

The student role is also implemented: a registered student can review offers, see why they meet or do not meet the criteria, submit an application with a resume URL and short statement, and withdraw a pending application.

## Technology

| Layer | Technology |
|---|---|
| Frontend | React 18, Vite 5, React Router 6, Axios |
| Backend | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA, Jakarta Validation |
| Security | Spring Security 6, Google OAuth 2.0 / OpenID Connect, session cookies, CSRF, CORS, RBAC |
| Database | MySQL 8 |
| Build | Maven and npm |

## Project structure

```text
Placement_Student_Selection_MT2026083/
├── backend/                 Spring Boot REST API
├── db/
│   ├── create_placement.sql Non-destructive database and table creation
│   ├── alter_placement.sql  Keys, checks, and indexes
│   └── insert_placement.sql Fictional offers and candidate records
├── docs/
│   ├── Deliverable2_Database_Design.pdf
│   ├── Project_Report_Placement_Student_Selection.pdf
│   ├── database_design_source.md
│   ├── project_report_source.md
│   └── PDF rendering scripts
└── frontend/                React single-page application
```

## Prerequisites

- JDK 17 and Maven
- Node.js 18+ and npm
- MySQL 8.0.16+ (the schema uses enforced `CHECK` constraints)
- A Google OAuth web client and separate Admin and student Google accounts

## Setup

### 1. Configure Google OAuth

Create a Web application OAuth client in Google Cloud Console. Add the frontend origin `http://localhost:5173` and this exact redirect URI:

```text
http://localhost:8080/login/oauth2/code/google
```

Add the Outreach employee account and student account as OAuth test users. Keep the client secret out of Git.

### 2. Configure and load MySQL

Edit the two login emails in `db/insert_placement.sql` so the Outreach employee and **Rushirajsinh Dabhi (MT2026083)** have separate Google accounts. Other fictional candidate addresses are data records only. Run these scripts once, in order, against a fresh schema:

```bash
mysql -u root -p < db/create_placement.sql
mysql -u root -p < db/alter_placement.sql
mysql -u root -p < db/insert_placement.sql
```

`create_placement.sql` does not drop an existing database. The `alter` and `insert` scripts are intended to run once. Hibernate validates the schema; the SQL files define it.

### 3. Start the backend

Set local environment variables (do not commit credentials):

```bash
export GOOGLE_CLIENT_ID="your-google-client-id"
export GOOGLE_CLIENT_SECRET="your-google-client-secret"
export DB_PASSWORD="your-mysql-password"
cd backend
mvn spring-boot:run
```

The API listens at `http://localhost:8080`. Optional settings are `DB_URL` (default `jdbc:mysql://localhost:3306/placement_db`), `DB_USER` (default `root`), `FRONTEND_URL` (default `http://localhost:5173`), and `ADMIN_DEPARTMENT` (default `Outreach`).

### 4. Start the frontend

In a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Use `localhost` consistently so the browser session cookie and CORS origin match the configuration.

## Roles and permissions

Google verifies identity. The verified email is looked up in the local database:

| Local record | Role | Access |
|---|---|---|
| Employee in the `Outreach` department | `ADMIN` | Review offers and candidates; filter and select or decline applicants |
| Registered student | `USER` | Review eligible offers; submit or withdraw own pending application |
| Employee outside Outreach or unknown email | Rejected | No application access |

Use separate Google accounts and separate browser profiles for the Admin and Normal User demonstration.

## Main flows and exception examples

**Outreach Admin:** sign in -> open an offer -> browse all students and their application states -> filter by grade/CGPA, domain, specialisation, status, or search -> inspect eligibility reasons -> select an eligible pending applicant or decline a pending application.

**Student:** sign in -> view offers and eligibility explanations -> apply with a valid HTTP(S) resume link and a note -> optionally withdraw a pending application.

For the exception demonstration, try an invalid resume URL, blank statement, duplicate application, an ineligible student, a closed offer, an expired deadline, a selection after intake is full, a student opening an Admin endpoint, or a state-changing request with a missing CSRF token. These return handled 400, 401, 403, 404, or 409 responses. Unexpected errors return a generic 500 response without exposing stack traces or SQL details.

## API overview

| Method | Endpoint | Permission | Purpose |
|---|---|---|---|
| `GET` | `/api/auth/me` | Signed in | Current email, name, and role |
| `POST` | `/api/auth/logout` | Signed in | End the session (CSRF required) |
| `GET` | `/api/admin/offers` | Admin | Search, filter, and paginate offers |
| `GET` | `/api/admin/offers/{id}` | Admin | Offer and selection summary |
| `GET` | `/api/admin/offers/{id}/candidates` | Admin | Filter all students and show applications / eligibility |
| `GET` | `/api/admin/domains` | Admin | Domain filter options |
| `GET` | `/api/admin/specialisations?domainId=` | Admin | Specialisation filter options |
| `PUT` | `/api/admin/offers/{id}/applications/{appId}/select` | Admin | Select an eligible pending applicant |
| `PUT` | `/api/admin/offers/{id}/applications/{appId}/reject` | Admin | Decline a pending application |
| `GET` | `/api/student/offers` | Normal User | View offers and personal eligibility/application state |
| `POST` | `/api/student/offers/{id}/applications` | Normal User | Apply to an offer |
| `DELETE` | `/api/student/offers/{id}/applications` | Normal User | Withdraw a pending application |

Offer candidate list filters are `domainId`, `specialisationId`, `minimumCgpa`, `applicationStatus` (`ALL`, `NOT_APPLIED`, `APPLIED`, `SELECTED`, `REJECTED`, `WITHDRAWN`), `search`, `page`, and `size`.

## Database design and report

The focused database design includes the relevant classes, conceptual diagram, object-relational mapping, relational schema, constraints, and complete SQL scripts in `docs/Deliverable2_Database_Design.pdf`. The detailed implementation report, demo plan, and viva change map are in `docs/Project_Report_Placement_Student_Selection.pdf`. Editable sources and PDF renderers are in `docs/`.

## Assignment criteria map

| Criterion | Location |
|---|---|
| Software (40%): web frontend and backend | `frontend/src/pages`, `components`, `api`; `backend/src/main/java/com/esd/placement/{controller,service,repository,entity,dto}` |
| Software (40%): Google OAuth, Admin/Normal User RBAC, separate accounts | `backend/.../security`, `frontend/src/context/AuthContext.jsx`, `ProtectedRoute.jsx`, `db/insert_placement.sql` and setup instructions |
| Software (40%): validation, exception paths, complete application flow | `ApplyRequest`, service rules, `GlobalExceptionHandler`, `RestSecurityErrorHandler`, README and demo report |
| Database design (20%): conceptual, logical, implementation SQL | `docs/Deliverable2_Database_Design.pdf`, `db/*.sql` |
| Individual demo (40%): normal flow, exception flow, role login, feature-change knowledge | Project report demo section and viva change map |

## Viva change map

- **Change offer or student fields:** update the entity, matching SQL column, DTO mapping, and the relevant offer or candidate page.
- **Change eligibility rules:** update `PlacementServiceImpl.eligibilityReasons`; retain matching offer-level grade/filter meaning and update demo data/report.
- **Change candidate filters:** update `CandidateStatusFilter`, `StudentRepository.findCandidates`, `PlacementServiceImpl.listCandidates`, controller parameters, and `OfferCandidatesPage`.
- **Change selection or application rules:** update `PlacementServiceImpl`, the applicable controller/DTO, and database constraints if the rule is data-wide.
- **Change role mapping:** update `CustomOidcUserService`, `SecurityConfig`, OAuth redirect handling, and `ProtectedRoute`.
- **Change API errors:** update `ApiException` / `GlobalExceptionHandler` / `RestSecurityErrorHandler` and the frontend error formatter.
- **Change the schema:** update `db/create_placement.sql` or `db/alter_placement.sql`, matching JPA entities, and the database design source/PDF.

## Git history

This project has its own Git repository. Commits should reflect work actually performed with real author and commit dates; the repository does not claim work occurred on a different date.
