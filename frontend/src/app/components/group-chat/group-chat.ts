import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { GroupService } from '../../services/group';
import { GroupReactionService } from '../../services/group-reaction';
import { UserService } from '../../services/user';
import { AuthService } from '../../services/auth';
import { Group, GroupMessage, GroupMember } from '../../models/group.model';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-group-chat',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './group-chat.html',
  styleUrl: './group-chat.scss'
})
export class GroupChat implements OnChanges {
  @Input() activeGroup: Group | null = null;

  @Output() groupUpdated = new EventEmitter<Group>();
  @Output() groupLeft = new EventEmitter<void>();
  @Output() forwardRequested = new EventEmitter<GroupMessage>();

  messages: GroupMessage[] = [];
  newMessageText = '';

  messageSearchOpen = false;
  messageSearchQuery = '';

  openPickerId: number | null = null;
  replyingTo: GroupMessage | null = null;

  availableEmojis = ['👍', '❤️', '😂', '😮', '😢', '🔥'];

  groupInfoOpen = false;
  editName = '';
  editDescription = '';
  editPicture = '';

  memberSearch = '';
  memberSearchResults: User[] = [];

  currentUsername: string | null = null;

  constructor(
    private groupService: GroupService,
    private groupReactionService: GroupReactionService,
    private userService: UserService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['activeGroup'] && this.activeGroup) {
      this.currentUsername = this.authService.getUsername();
      this.openPickerId = null;
      this.replyingTo = null;
      this.groupInfoOpen = false;
      this.resetEditFields();
      this.loadMessages();
    }
  }

  private resetEditFields(): void {
    if (!this.activeGroup) return;
    this.editName = this.activeGroup.name;
    this.editDescription = this.activeGroup.description ?? '';
    this.editPicture = this.activeGroup.picture ?? '';
  }

  get isAdmin(): boolean {
    return this.activeGroup?.myRole === 'ADMIN';
  }

  get inviteLink(): string {
    if (!this.activeGroup?.inviteCode) return '';
    return `${window.location.origin}/join/${this.activeGroup.inviteCode}`;
  }

  loadMessages(): void {
    if (!this.activeGroup) return;
    this.groupService.getMessages(this.activeGroup.id).subscribe({
      next: (data) => {
        this.messages = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  get filteredMessages(): GroupMessage[] {
    if (!this.messageSearchQuery.trim()) return this.messages;
    const q = this.messageSearchQuery.toLowerCase();
    return this.messages.filter(m => m.content.toLowerCase().includes(q));
  }

  openPicker(msgId: number): void {
    this.openPickerId = this.openPickerId === msgId ? null : msgId;
  }

  closePicker(): void {
    this.openPickerId = null;
  }

  setReply(msg: GroupMessage): void {
    this.replyingTo = msg;
    this.openPickerId = null;
  }

  cancelReply(): void {
    this.replyingTo = null;
  }

  sendMessage(): void {
    if (!this.newMessageText.trim() || !this.activeGroup) return;

    this.groupService.sendMessage(
      this.activeGroup.id,
      this.newMessageText,
      this.replyingTo?.id
    ).subscribe({
      next: (message) => {
        this.messages.push(message);
        this.newMessageText = '';
        this.replyingTo = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  react(msg: GroupMessage, emoji: string): void {
    this.groupReactionService.toggleReaction(msg.id, emoji).subscribe({
      next: (reactions) => {
        msg.reactions = reactions;
        this.openPickerId = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  forward(msg: GroupMessage): void {
    this.openPickerId = null;
    this.forwardRequested.emit(msg);
  }

  toggleStar(msg: GroupMessage): void {
    this.groupService.toggleStar(msg.id).subscribe({
      next: (updated) => {
        msg.starred = updated.starred;
        this.openPickerId = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  toggleMessageSearch(): void {
    this.messageSearchOpen = !this.messageSearchOpen;
    if (!this.messageSearchOpen) this.messageSearchQuery = '';
  }

  closeMessageSearch(): void {
    this.messageSearchOpen = false;
    this.messageSearchQuery = '';
  }

  onMessageSearch(): void {
    this.cdr.detectChanges();
  }

  toggleGroupInfo(): void {
    this.groupInfoOpen = !this.groupInfoOpen;
    if (this.groupInfoOpen) {
      this.resetEditFields();
      this.memberSearch = '';
      this.memberSearchResults = [];
    }
  }

  onPictureSelected(event: Event): void {
    if (!this.isAdmin) return;
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      this.editPicture = reader.result as string;
      this.cdr.detectChanges();
    };
    reader.readAsDataURL(file);
  }

  saveGroupInfo(): void {
    if (!this.activeGroup || !this.isAdmin) return;
    this.groupService.updateGroup(this.activeGroup.id, {
      name: this.editName,
      description: this.editDescription,
      picture: this.editPicture
    }).subscribe({
      next: (group) => {
        this.activeGroup = group;
        this.groupUpdated.emit(group);
        this.loadMessages(); // da se odmah vidi sistemska poruka o izmeni
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  copyInviteLink(): void {
    if (!this.inviteLink) return;
    navigator.clipboard.writeText(this.inviteLink);
  }

  regenerateInviteLink(): void {
    if (!this.activeGroup || !this.isAdmin) return;
    this.groupService.regenerateInviteCode(this.activeGroup.id).subscribe({
      next: (group) => {
        this.activeGroup = group;
        this.groupUpdated.emit(group);
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  onMemberSearch(): void {
    if (!this.memberSearch.trim() || !this.activeGroup) {
      this.memberSearchResults = [];
      return;
    }
    const existingIds = this.activeGroup.members.map(m => m.userId);
    this.userService.searchUsers(this.memberSearch).subscribe({
      next: (data) => {
        this.memberSearchResults = data.filter(u => !existingIds.includes(u.id));
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  addMember(user: User): void {
    if (!this.activeGroup || !this.isAdmin) return;
    this.groupService.addMember(this.activeGroup.id, user.id).subscribe({
      next: (group) => {
        this.activeGroup = group;
        this.groupUpdated.emit(group);
        this.memberSearch = '';
        this.memberSearchResults = [];
        this.loadMessages();
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  removeMember(member: GroupMember): void {
    if (!this.activeGroup || !this.isAdmin) return;
    this.groupService.removeMember(this.activeGroup.id, member.userId).subscribe({
      next: (group) => {
        this.activeGroup = group;
        this.groupUpdated.emit(group);
        this.loadMessages();
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  toggleAdmin(member: GroupMember): void {
    if (!this.activeGroup || !this.isAdmin) return;
    const makeAdmin = member.role !== 'ADMIN';
    this.groupService.setAdmin(this.activeGroup.id, member.userId, makeAdmin).subscribe({
      next: (group) => {
        this.activeGroup = group;
        this.groupUpdated.emit(group);
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }
}
