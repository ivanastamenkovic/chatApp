import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { UserService } from '../../services/user';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './profile.html',
  styleUrl: './profile.scss'
})
export class Profile implements OnInit {
  profilePicture = '';

  firstName = '';
  lastName = '';
  email = '';
  phoneNumber = '';
  about = '';

  profileMessage = '';
  profileError = '';

  currentPassword = '';
  newPassword = '';
  confirmPassword = '';

  passwordMessage = '';
  passwordError = '';

  constructor(
    private userService: UserService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.userService.getMyProfile().subscribe({
      next: (user) => {
        this.profilePicture = user.profilePicture ?? '';
        this.firstName = user.firstName;
        this.lastName = user.lastName;
        this.email = user.email;
        this.phoneNumber = user.phoneNumber ?? '';
        this.about = user.about ?? '';
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  onFileSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;

    const reader = new FileReader();
    reader.onload = () => {
      this.profilePicture = reader.result as string;
      this.cdr.detectChanges();
    };
    reader.readAsDataURL(file);
  }

  saveProfile(): void {
    this.profileMessage = '';
    this.profileError = '';

    this.userService.updateProfile({
      profilePicture: this.profilePicture,
      firstName: this.firstName,
      lastName: this.lastName,
      email: this.email,
      phoneNumber: this.phoneNumber.trim() || undefined,
      about: this.about
    }).subscribe({
      next: (user) => {
        this.profileMessage = 'Profil je uspešno ažuriran.';
        localStorage.setItem('firstName', user.firstName);
        localStorage.setItem('lastName', user.lastName);
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.profileError = err.error ?? 'Greška pri čuvanju.';
        this.cdr.detectChanges();
      }
    });
  }

  changePassword(): void {
    this.passwordMessage = '';
    this.passwordError = '';

    this.userService.changePassword({
      currentPassword: this.currentPassword,
      newPassword: this.newPassword,
      confirmPassword: this.confirmPassword
    }).subscribe({
      next: () => {
        this.passwordMessage = 'Lozinka je uspešno promenjena. Proverite email.';
        this.currentPassword = '';
        this.newPassword = '';
        this.confirmPassword = '';
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.passwordError = err.error ?? 'Greška pri promeni lozinke.';
        this.cdr.detectChanges();
      }
    });
  }
}
