import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user.service';
import { AuthService } from '../../services/auth.service';
import { Profile } from '../../models';

// PB-04: view and edit my profile
@Component({
  selector: 'app-profile',
  imports: [FormsModule],
  templateUrl: './profile.html'
})
export class ProfilePage implements OnInit {
  private userService = inject(UserService);
  private auth = inject(AuthService);

  profile: Profile | null = null;
  form = { name: '', phone: '', address: '', licenseNo: '' };
  message = '';
  error = '';
  saving = false;

  ngOnInit(): void {
    this.userService.getMyProfile().subscribe({
      next: p => {
        this.profile = p;
        this.form = { name: p.name, phone: p.phone ?? '', address: p.address ?? '', licenseNo: p.licenseNo ?? '' };
      },
      error: () => this.error = 'Could not load your profile'
    });
  }

  save(): void {
    this.message = '';
    this.error = '';
    this.saving = true;
    this.userService.updateMyProfile(this.form).subscribe({
      next: p => {
        this.saving = false;
        this.profile = p;
        this.auth.updateName(p.name);
        this.message = 'Profile saved';
      },
      error: err => {
        this.saving = false;
        this.error = err.error?.message ?? 'Could not save your profile';
      }
    });
  }
}
