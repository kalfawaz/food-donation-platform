# Technical Documentation (PB-34)

## 1. Architecture
Three tiers (see the project report, Section 8):

| Tier | Technology | Folder |
|---|---|---|
| Presentation | Angular 20 (TypeScript), standalone components, route guards by role | `frontend/` |
| Application | Spring Boot 3.3 (Java 17): Spring Security + JWT, controllers, services, Spring Data JPA repositories | `backend/` |
| Data | MySQL 8 in Docker; food images in `backend/uploads/` | `backend/docker-compose.yml` |

Request flow: Angular page > service (`HttpClient`, the interceptor adds the JWT) > Spring Security (`JwtFilter` checks the token, role and that the account is not disabled) > controller (`@PreAuthorize` for the role) > service (business rules, every status change saves a `status_history` row) > repository > MySQL.

## 2. Backend packages (`com.fooddonation`)

| Package | Content |
|---|---|
| `controller` | `AuthController`, `UserController`, `DonationController`, `RequestController`, `AssignmentController`, `AdminController`, `ImageController` |
| `service` | `AuthService`, `UserService`, `DonationService`, `RequestService`, `AssignmentService`, `AdminService`, `ImageStorageService` |
| `repository` | Spring Data JPA interfaces, one per table |
| `model` | Entities `User`, `Donation`, `DonationRequest`, `Assignment`, `StatusHistory`; enums `Role`, `DonationStatus`, `RequestStatus` |
| `dto` | Records sent and received by the API (the entities are never sent directly) |
| `security` | `SecurityConfig`, `JwtFilter`, `JwtUtil` |
| `exception` | `BadRequestException` (400), `ForbiddenException` (403), `NotFoundException` (404), `ConflictException` (409), `GlobalExceptionHandler` (returns `{ "message": "..." }`) |
| `config` | `DataSeeder` creates the admin account on the first run |

## 3. Database
Tables are created by Hibernate (`ddl-auto=update`) from the entities:
`users`, `donations` (with `charity_id` and `removal_reason`), `donation_requests`, `assignments`, `status_history`.

Important rules:
- Requesting a donation uses one conditional `UPDATE ... WHERE status = 'AVAILABLE'`, so two charities can never get the same food (`DonationRepository.markRequestedIfAvailable`).
- EXPIRED is not stored: an AVAILABLE donation whose expiry time has passed is shown as EXPIRED (`DonationResponse.displayStatus`).

## 4. Frontend structure (`frontend/src/app`)

| Folder | Content |
|---|---|
| `pages/` | One folder per page (login, register, profile, new-donation, my-donations, available-donations, donation-details, my-requests, received-requests, my-assignments, admin-dashboard, admin-donations, admin-deliveries, admin-users, admin-reports) |
| `services/` | `auth`, `user`, `donation`, `request`, `assignment`, `admin` |
| `guards/role.guard.ts` | Blocks pages by role and sends users to their own home page |
| `interceptors/token.interceptor.ts` | Adds `Authorization: Bearer <token>` to every request |
| `models.ts` | Types, food categories, `homeFor(role)`, `isNearExpiry()` |

## 5. Configuration
`backend/src/main/resources/application.properties`: database, JWT secret (change it for a real deployment), upload folder and the 2 MB image limit, CORS address of the Angular app.

## 6. Running and testing
See the main `README.md` for setup and `docs/TEST_CASES.md` for the UAT results.
