# Smart Food Donation and Redistribution Platform

A simple web management system that connects **food donors**, **charities** and **volunteers** so surplus food is delivered before it expires.

**Team:** Khalid Alfawaz (Team Leader), Youssef Ali Alkhathami
**Course:** CS6180 Advanced Software Engineering

## Technology

| Part | Technology |
|---|---|
| Frontend | Angular 20 (TypeScript) |
| Backend | Spring Boot 3.3 (Java 17) |
| Database | MySQL 8 with Spring Data JPA |
| Security | Spring Security, JWT, BCrypt |

## Project structure

```
food-donation-platform/
├── frontend/                       Angular application
│   └── src/app/
│       ├── pages/                  login, register, new-donation, my-donations, available-donations
│       ├── services/               auth.service.ts, donation.service.ts
│       ├── guards/                 role.guard.ts (blocks pages by role)
│       └── interceptors/           token.interceptor.ts (adds the login token)
└── backend/                        Spring Boot application
    └── src/main/java/com/fooddonation/
        ├── controller/             REST API (AuthController, DonationController)
        ├── service/                Business rules (AuthService, DonationService)
        ├── repository/             Database access (Spring Data JPA)
        ├── model/                  Entities: User, Donation, DonationRequest, Assignment, StatusHistory
        ├── dto/                    Data sent and received by the API
        ├── security/               JWT and Spring Security setup
        ├── exception/              Error messages returned as JSON
        └── config/                 Creates the default admin account
```

## What you need to install

- Git
- JDK 17 or newer
- Node.js 20.19 or newer (22 LTS recommended) and Angular CLI: `npm install -g @angular/cli`
- Docker Desktop (runs MySQL 8)
- IntelliJ IDEA (backend) and VS Code (frontend)
- Postman (to test the API)

## How to run

### 1. Database (Docker)
Open Docker Desktop, then in the `backend` folder run:
```
cd backend
docker compose up -d
```
The database `food_donation` and all tables are created automatically when the backend starts (login `root` / `root`).

### 2. Backend
1. In IntelliJ: **File > Open** and choose the `backend` folder. Wait for Maven to download the libraries.
2. Run `FoodDonationApplication`.
3. The API runs at `http://localhost:8080`.

### 3. Frontend
```
cd frontend
npm install
ng serve
```
Open `http://localhost:4200`.

### After every `git pull`
`ng serve` reloads the frontend by itself, but the **backend does not**. Always:
1. In IntelliJ press **Stop** (red square).
2. In the Maven panel press **Reload All Maven Projects** (in case `pom.xml` changed).
3. Run `FoodDonationApplication` again.

Otherwise the new pages call API endpoints that the old backend does not have (404), see DEF-04 in [docs/TEST_CASES.md](docs/TEST_CASES.md).

### Default admin account
Created automatically on the first run: **admin@fooddonation.com** / **admin123**

## API

| Method | Endpoint | Who | Story |
|---|---|---|---|
| POST | /api/auth/register | Anyone | PB-01 |
| POST | /api/auth/login | Anyone | PB-02 |
| GET / PUT | /api/users/me | Logged in | PB-04 |
| POST | /api/donations | Donor | PB-05, PB-06 |
| GET | /api/donations/mine | Donor | PB-05 |
| PUT | /api/donations/{id} | Donor (owner) | PB-08 |
| PATCH | /api/donations/{id}/cancel | Donor (owner) | PB-08 |
| POST | /api/donations/{id}/image | Donor (owner) | PB-07 |
| GET | /api/images/{file} | Anyone | PB-07 |
| GET | /api/donations?q=&category=&location= | Charity, Admin | PB-09, PB-10 |
| GET | /api/donations/{id} | Logged in | PB-13 |
| POST | /api/donations/{id}/requests | Charity | PB-11 |
| GET | /api/requests/mine | Charity | PB-21 |
| GET | /api/requests/received | Donor | PB-12 |
| PATCH | /api/requests/{id} | Donor (owner) | PB-12 |
| GET | /api/admin/donations?status=APPROVED | Admin | PB-15 |
| POST | /api/admin/donations/{id}/assign | Admin | PB-15 |
| GET | /api/assignments/mine | Volunteer | PB-16 |
| PATCH | /api/assignments/{id}/pickup | Volunteer (assigned) | PB-17 |
| PATCH | /api/assignments/{id}/deliver | Volunteer (assigned) | PB-18 |
| PATCH | /api/donations/{id}/receipt | Charity (receiving) | PB-19 |
| GET | /api/donations/{id}/history | People involved, Admin | PB-20 |
| GET | /api/admin/users?role= | Admin | PB-22 |
| PATCH | /api/admin/users/{id}/disable, /enable | Admin | PB-22 |
| GET | /api/admin/donations?status= | Admin | PB-24 |
| PATCH | /api/admin/donations/{id}/remove | Admin | PB-23 |
| GET | /api/admin/dashboard | Admin | PB-25 |
| GET | /api/admin/reports/monthly?year= | Admin | PB-26 |

Errors are returned as JSON: `{ "message": "..." }` with status 400, 403, 404 or 409.

## Testing

User Acceptance Testing scenarios, results and the defects we found: [docs/TEST_CASES.md](docs/TEST_CASES.md)

## Documentation

- [User Guide](docs/USER_GUIDE.md): how each role uses the system
- [Technical Documentation](docs/TECHNICAL.md): architecture, packages, database, configuration

## How we work with Git

1. **Always pull before you start:** `git pull`
2. Commit small pieces with the backlog ID in the message:
   `git commit -m "PB-05: create donation form"`
3. Push when it works: `git push`
4. To avoid conflicts, do not edit the same file at the same time. Tell each other which part you are working on.
