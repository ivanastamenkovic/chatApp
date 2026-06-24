import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { AdminService } from '../../services/admin';
import { AuthService } from '../../services/auth';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './admin.html',
  styleUrl: './admin.scss'
})
export class Admin implements OnInit {
  pendingUsers: User[] = [];
  message = '';

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
) {}

  ngOnInit(): void {
    this.loadPendingUsers();
  }

  loadPendingUsers(): void {
    this.adminService.getPendingUsers().subscribe({
      next: (data) => {
        this.pendingUsers = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  approve(user: User): void {
    this.adminService.approveUser(user.id).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je odobren.`;
        this.loadPendingUsers();
      },
      error: (err) => console.error(err)
    });
  }

  reject(user: User): void {
    if (!confirm(`Da li ste sigurni da želite da odbijete korisnika ${user.username}?`)) return;

    this.adminService.rejectUser(user.id).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je odbijen.`;
        this.loadPendingUsers();
      },
      error: (err) => console.error(err)
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
