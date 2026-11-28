import { Component, inject, OnInit } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../services/admin.service';
import { Role, UserSummary } from '../../models';

// PB-22: the administrator manages users and accounts
@Component({
  selector: 'app-admin-users',
  imports: [DatePipe, FormsModule],
  templateUrl: './admin-users.html'
})
export class AdminUsers implements OnInit {
  private admin = inject(AdminService);

  roles: Role[] = ['DONOR', 'CHARITY', 'VOLUNTEER', 'ADMIN'];
  roleFilter: Role | '' = '';
  users: UserSummary[] = [];
  error = '';
  message = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.admin.getUsers(this.roleFilter).subscribe({
      next: list => this.users = list,
      error: () => this.error = 'Could not load users'
    });
  }

  toggle(u: UserSummary): void {
    this.error = '';
    this.admin.setDisabled(u.userId, !u.disabled).subscribe({
      next: updated => {
        this.message = `${updated.name} is now ${updated.disabled ? 'disabled' : 'active'}.`;
        this.load();
      },
      error: err => this.error = err.error?.message ?? 'Could not change the account'
    });
  }
}
