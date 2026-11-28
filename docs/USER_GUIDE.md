# User Guide (PB-34)

Smart Food Donation and Redistribution Platform. Open the website, then **Register** (or **Log in**). After login, each user goes to their own home page.

## Food Donor
1. **New Donation**: enter food type, category, quantity, preparation time, expiry time and pickup location. A photo (JPG/PNG, max 2 MB) is optional. Press **Publish**.
2. **My Donations**: see all your donations and their status. While a donation is AVAILABLE you can **Edit** or **Cancel** it.
3. **Requests**: when a charity requests your food, press **Approve** or **Reject**. Rejected food becomes available again.
4. Open **View** on a donation to see its details and its history (who did what and when).

## Charity
1. **Available Donations**: search by food name, filter by category and location. Food that expires within 3 hours has a red **Expires soon** label.
2. Open **View**, add an optional note and press **Request**.
3. **My Requests**: follow each request (PENDING, APPROVED, REJECTED) and the delivery (ASSIGNED, PICKED_UP, DELIVERED).
4. When the food arrives, press **Confirm receipt**. The donation becomes COMPLETED.
5. Add your address in **My Profile** (click your name) so the volunteer knows where to deliver.

## Volunteer
1. **My Deliveries** shows each delivery the administrator assigned to you: where to pick up (donor, address, phone) and where to deliver (charity, address, phone).
2. Press **Confirm pickup** when you collect the food, then **Confirm delivery** when you hand it over.

## Administrator
Default account: **admin@fooddonation.com / admin123** (change the password before a real deployment).
1. **Dashboard**: available donations, donations waiting for a volunteer, deliveries in progress, completed this month, portions delivered, users.
2. **Donations**: all donations with a status filter and search. **Remove** a fake or wrong listing and write the reason (the donor sees it).
3. **Deliveries**: choose a volunteer for each approved donation and press **Assign**; follow deliveries in progress.
4. **Users**: filter by role, **Disable** or **Enable** accounts. A disabled user cannot log in.
5. **Reports**: monthly numbers for a year (created, completed, cancelled, expired, portions delivered) and **Print / Save as PDF**.

## Donation statuses
AVAILABLE > REQUESTED > APPROVED > ASSIGNED > PICKED_UP > DELIVERED > COMPLETED.
Also: CANCELLED (by the donor or removed by the admin) and EXPIRED (expiry time passed before anyone requested it).
