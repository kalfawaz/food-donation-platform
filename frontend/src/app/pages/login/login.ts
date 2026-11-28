import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { homeFor } from '../../models';

@Component({
  selector: 'app-login',
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html'
})
export class Login implements OnInit {
  private auth = inject(AuthService);
  private router = inject(Router);

  email = '';
  password = '';
  error = '';
  loading = false;

  // Someone who is already logged in does not need the login page (DEF-04)
  ngOnInit(): void {
    const user = this.auth.currentUser();
    if (user) {
      this.router.navigate([homeFor(user.role)]);
    }
  }

  submit(): void {
    this.error = '';
    this.loading = true;
    this.auth.login(this.email, this.password).subscribe({
      next: user => {
        this.loading = false;
        // Send each role to its own home page (DEF-04)
        this.router.navigate([homeFor(user.role)]);
      },
      error: err => {
        this.loading = false;
        this.error = err.error?.message ?? 'Could not connect to the server';
      }
    });
  }
}
