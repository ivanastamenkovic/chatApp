import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { GroupService } from '../../services/group';
import { AuthService } from '../../services/auth';

@Component({
  selector: 'app-join-group',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './join-group.html',
  styleUrl: './join-group.scss'
})
export class JoinGroup implements OnInit {
  status: 'loading' | 'success' | 'error' | 'not-logged-in' = 'loading';
  errorMessage = '';
  groupName = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private groupService: GroupService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const code = this.route.snapshot.paramMap.get('code');

    if (!code) {
      this.status = 'error';
      this.errorMessage = 'Invalid invite link.';
      return;
    }

    if (!this.authService.isLoggedIn()) {
      localStorage.setItem('pendingInviteCode', code);
      this.status = 'not-logged-in';
      return;
    }

    this.joinGroup(code);
  }

  private joinGroup(code: string): void {
    this.groupService.joinByCode(code).subscribe({
      next: (group) => {
        this.status = 'success';
        this.groupName = group.name;
        localStorage.removeItem('pendingInviteCode');
        this.cdr.detectChanges();

        setTimeout(() => {
          this.router.navigate(['/chat'], { queryParams: { groupId: group.id } });
        }, 1500);
      },
      error: (err: any) => {
        this.status = 'error';
        this.errorMessage = err?.error || 'The invite link is invalid or has expired.';
        this.cdr.detectChanges();
      }
    });
  }
}