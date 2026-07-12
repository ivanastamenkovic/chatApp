import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {
  username = '';
  password = '';
  errorMessage = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  onSubmit(): void {
    this.errorMessage = '';
    this.authService.login({
      username: this.username,
      password: this.password
    }).subscribe({
      next: (response) => {
        if (response.role === 'ADMIN') {
          this.router.navigate(['/admin']);
          return;
        }

        const pendingCode = localStorage.getItem('pendingInviteCode');
        if (pendingCode) {
          this.router.navigate(['/join', pendingCode]);
        } else {
          this.router.navigate(['/chat']);
        }
      },
      error: (err) => {
        this.errorMessage = err.error || 'Greška prilikom prijave.';
        this.cdr.detectChanges();
      }
    });
  }
}
