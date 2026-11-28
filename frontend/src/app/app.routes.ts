import { Routes } from '@angular/router';
import { roleGuard } from './guards/role.guard';
import { Login } from './pages/login/login';
import { Register } from './pages/register/register';
import { NewDonation } from './pages/new-donation/new-donation';
import { MyDonations } from './pages/my-donations/my-donations';
import { AvailableDonations } from './pages/available-donations/available-donations';
import { ProfilePage } from './pages/profile/profile';
import { DonationDetails } from './pages/donation-details/donation-details';
import { MyRequests } from './pages/my-requests/my-requests';
import { ReceivedRequests } from './pages/received-requests/received-requests';
import { MyAssignments } from './pages/my-assignments/my-assignments';
import { AdminDeliveries } from './pages/admin-deliveries/admin-deliveries';
import { AdminUsers } from './pages/admin-users/admin-users';
import { AdminDashboard } from './pages/admin-dashboard/admin-dashboard';
import { AdminDonations } from './pages/admin-donations/admin-donations';
import { AdminReports } from './pages/admin-reports/admin-reports';

export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'donations/new', component: NewDonation, canActivate: [roleGuard], data: { roles: ['DONOR'] } },
  { path: 'donations/mine', component: MyDonations, canActivate: [roleGuard], data: { roles: ['DONOR'] } },
  { path: 'donations/:id/edit', component: NewDonation, canActivate: [roleGuard], data: { roles: ['DONOR'] } },
  { path: 'donations/:id', component: DonationDetails, canActivate: [roleGuard] },
  { path: 'donations', component: AvailableDonations, canActivate: [roleGuard], data: { roles: ['CHARITY', 'ADMIN'] } },
  { path: 'requests/received', component: ReceivedRequests, canActivate: [roleGuard], data: { roles: ['DONOR'] } },
  { path: 'requests/mine', component: MyRequests, canActivate: [roleGuard], data: { roles: ['CHARITY'] } },
  { path: 'assignments/mine', component: MyAssignments, canActivate: [roleGuard], data: { roles: ['VOLUNTEER'] } },
  { path: 'admin/deliveries', component: AdminDeliveries, canActivate: [roleGuard], data: { roles: ['ADMIN'] } },
  { path: 'admin/dashboard', component: AdminDashboard, canActivate: [roleGuard], data: { roles: ['ADMIN'] } },
  { path: 'admin/donations', component: AdminDonations, canActivate: [roleGuard], data: { roles: ['ADMIN'] } },
  { path: 'admin/reports', component: AdminReports, canActivate: [roleGuard], data: { roles: ['ADMIN'] } },
  { path: 'admin/users', component: AdminUsers, canActivate: [roleGuard], data: { roles: ['ADMIN'] } },
  { path: 'profile', component: ProfilePage, canActivate: [roleGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
];
