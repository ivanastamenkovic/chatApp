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
  blockedUsers: User[] = [];
  activeUsers: User[] = [];

  message = '';
  errorMessage = '';

  constructor(
    private adminService: AdminService,
    private authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.reloadAllLists();
  }

  private reloadAllLists(): void {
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

  loadBlockedUsers(): void {
    this.adminService.getBlockedUsers().subscribe({
      next: (data) => {
        this.blockedUsers = data;
        this.cdr.detectChanges();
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

  approve(user: User): void {
    this.message = '';
    this.errorMessage = '';
    this.adminService.approveUser(user.id).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je odobren.`;
        this.reloadAllLists();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error || 'Greška prilikom odobravanja korisnika.';
        this.cdr.detectChanges();
      }
    });
  }

  reject(user: User): void {
    if (!confirm(`Da li ste sigurni da želite da odbijete korisnika ${user.username}?`)) return;

    this.message = '';
    this.errorMessage = '';
    this.adminService.rejectUser(user.id).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je odbijen.`;
        this.loadPendingUsers();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error || 'Greška prilikom odbijanja korisnika.';
        this.cdr.detectChanges();
      }
    });
  }

  promptBlock(user: User): void {
    const reason = prompt(`Unesite razlog blokade za korisnika ${user.username}:`);
    if (reason === null) return;
    if (!reason.trim()) {
      alert('Razlog blokade ne može biti prazan.');
      return;
    }

    this.message = '';
    this.errorMessage = '';
    this.adminService.blockUser(user.id, reason).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je blokiran.`;
        this.reloadAllLists();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error || 'Greška prilikom blokiranja korisnika.';
        this.cdr.detectChanges();
      }
    });
  }

  unblock(user: User): void {
    if (!confirm(`Da li ste sigurni da želite da odblokirate korisnika ${user.username}?`)) return;

    this.message = '';
    this.errorMessage = '';
    this.adminService.unblockUser(user.id).subscribe({
      next: () => {
        this.message = `Korisnik ${user.username} je odblokiran.`;
        this.reloadAllLists();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.errorMessage = err.error || 'Greška prilikom odblokiranja korisnika.';
        this.cdr.detectChanges();
      }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
