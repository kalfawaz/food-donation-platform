# User Acceptance Testing (PB-31)

The whole system (Angular + Spring Boot + MySQL in Docker) was tested by the team acting as the real users: donor, charity, volunteer and administrator.

## 1. Scenarios

| ID | Scenario (done by a team member as the real user) | Expected result | Result (28/11/2026) |
|---|---|---|---|
| UAT-01 | Register as a donor, publish a donation with a photo | Donation appears in My Donations as AVAILABLE | Pass |
| UAT-02 | Register as a charity, search for it, open it, request it | Request shows as PENDING in My Requests | Pass |
| UAT-03 | Donor approves the request | Request APPROVED for the charity | Pass |
| UAT-04 | Admin (admin@fooddonation.com) assigns a registered volunteer | Donation ASSIGNED, visible in the volunteer's My Deliveries | Pass |
| UAT-05 | Volunteer confirms pickup, then delivery | Status PICKED_UP, then DELIVERED | Pass |
| UAT-06 | Charity confirms receipt | Status COMPLETED; history shows 7 steps | Pass |
| UAT-07 | Admin opens Dashboard and Reports | Numbers match what was done in UAT-01 to UAT-06 | Pass |
| UAT-08 | Admin removes a fake listing with a reason | Donor sees the reason; listing gone for charities | Pass |
| UAT-09 | Admin disables a volunteer, the volunteer tries to log in | Login refused with a clear message | Pass |

## 2. Defects found

| ID | Found in | Description | Cause | Fix | Status |
|---|---|---|---|---|---|
| DEF-01 | First run of the backend (Sprint 1) | Backend could not start: "Access denied for user 'khalid'" | In `application.properties` the database URL and the username were on the same line, so MySQL received the Mac user name and an invalid timezone | Put the settings on separate lines (user `root`) and used `127.0.0.1` | Fixed |
| DEF-02 | First run of the frontend (Sprint 1) | `ng serve` crashed: "crypto.hash is not a function" | Node.js 20.4 is older than Angular 20 needs (20.19+) | Upgraded to Node.js 22 LTS; requirement added to the README | Fixed |
| DEF-03 | Testing the volunteer role (Sprint 3) | A volunteer who registered or logged in saw the Log in page | Login sent every non-donor to Available Donations, which volunteers may not open, so the guard sent them back to login | Every role now has its own home page (`homeFor(role)`) | Fixed |
| DEF-04 | UAT, admin Dashboard (Sprint 4) | The Dashboard page showed "Could not load the dashboard"; the browser console showed `GET /api/admin/dashboard 404 (Not Found)` | After `git pull`, the Angular dev server reloaded the new pages automatically, but the Spring Boot backend was still running the old (Sprint 3) build, which has no dashboard endpoint. Frontend and backend versions did not match | Stopped the backend, reloaded Maven and started it again, so it runs the Sprint 4 code. Added "restart the backend after every `git pull`" to the README | Fixed |

**Result: all 9 UAT scenarios passed. 4 defects were found and fixed.**
