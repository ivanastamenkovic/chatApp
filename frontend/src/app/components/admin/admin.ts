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
  blockedUsers: User[] = [];
  activeUsers: User[] = [];

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
) {}

  ngOnInit(): void {
    this.loadPendingUsers();
    this.loadBlockedUsers();
    this.loadActiveUsers();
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
        this.loadActiveUsers();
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


  loadBlockedUsers(): void {
    this.adminService.getBlockedUsers().subscribe({
      next: (data) => {
        this.blockedUsers = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  promptBlock(user: User): void {
    const reason = prompt(`Unesite razlog blokade za korisnika ${user.username}:`);
    if (reason === null) return;
    if (!reason.trim()) {
      alert('Razlog blokade ne može biti prazan.');
      return;
    }
    this.adminService.blockUser(user.id, reason).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je blokiran.`;
        this.loadPendingUsers();
        this.loadBlockedUsers();
        this.loadActiveUsers();
      },
      error: (err) => console.error(err)
    });
  }

  unblock(user: User): void {
    if (!confirm(`Da li ste sigurni da želite da odblokirate korisnika ${user.username}?`)) return;
    this.adminService.unblockUser(user.id).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je odblokiran.`;
        this.loadBlockedUsers();
        this.loadPendingUsers();
        this.loadActiveUsers();
      },
      error: (err) => console.error(err)
    });
  }

  loadActiveUsers(): void {
    this.adminService.getActiveUsers().subscribe({
      next: (data) => {
        this.activeUsers = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
