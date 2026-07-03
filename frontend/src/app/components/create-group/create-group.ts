import { Component, EventEmitter, OnInit, Output, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GroupService } from '../../services/group';
import { UserService } from '../../services/user';
import { Group } from '../../models/group.model';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-create-group',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-group.html',
  styleUrl: './create-group.scss'
})
export class CreateGroup implements OnInit {
  @Output() created = new EventEmitter<Group>();
  @Output() closed = new EventEmitter<void>();

  name = '';
  description = '';
  picture = '';
  memberSearch = '';
  searchResults: User[] = [];
  selectedMembers: User[] = [];

  constructor(
    private groupService: GroupService,
    private userService: UserService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {}

  onFileSelected(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      this.picture = reader.result as string;
      this.cdr.detectChanges();
    };
    reader.readAsDataURL(file);
  }

  onMemberSearch(): void {
    if (!this.memberSearch.trim()) {
      this.searchResults = [];
      return;
    }
    this.userService.searchUsers(this.memberSearch).subscribe({
      next: (data) => {
        this.searchResults = data.filter(u =>
          !this.selectedMembers.find(m => m.id === u.id)
        );
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  addMember(user: User): void {
    if (!this.selectedMembers.find(m => m.id === user.id)) {
      this.selectedMembers.push(user);
    }
    this.searchResults = [];
    this.memberSearch = '';
  }

  removeMember(user: User): void {
    this.selectedMembers = this.selectedMembers.filter(m => m.id !== user.id);
  }

  create(): void {
    if (!this.name.trim()) return;
    this.groupService.createGroup({
      name: this.name,
      description: this.description,
      picture: this.picture,
      memberIds: this.selectedMembers.map(m => m.id)
    }).subscribe({
      next: (group) => this.created.emit(group),
      error: (err) => console.error(err)
    });
  }

  close(): void {
    this.closed.emit();
  }
}
