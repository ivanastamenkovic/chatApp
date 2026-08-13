import {
  Component,
  Input,
  Output,
  EventEmitter,
  OnChanges,
  SimpleChanges,
  ChangeDetectorRef,
  OnInit
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { GroupService } from '../../services/group';
import { GroupReactionService } from '../../services/group-reaction';
import { UserService } from '../../services/user';
import { AuthService } from '../../services/auth';
import { Group, GroupMessage, GroupMember } from '../../models/group.model';
import { User, UserPublicProfile } from '../../models/user.model';
import { ConversationService } from '../../services/conversation';
import { MessageService } from '../../services/message';
import { Conversation } from '../../models/conversation.model';
import { VoiceService } from '../../services/voice';
import { VoiceMessageUploadResponse } from '../../models/voice-message.model';
import { WebsocketService } from '../../services/websocket';

@Component({
  selector: 'app-group-chat',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './group-chat.html',
  styleUrl: './group-chat.scss'
})
export class GroupChat implements OnInit, OnChanges {
  @Input() activeGroup: Group | null = null;

  @Output() groupUpdated = new EventEmitter<Group>();
  @Output() groupLeft = new EventEmitter<void>();
  @Output() forwardRequested = new EventEmitter<GroupMessage>();
  @Output() forwardCompleted = new EventEmitter<void>();

  messages: GroupMessage[] = [];
  newMessageText = '';

  messageSearchOpen = false;
  messageSearchQuery = '';

  openPickerId: number | null = null;
  openReactionId: number | null = null;
  replyingTo: GroupMessage | null = null;

  availableEmojis = ['👍', '❤️', '😂', '😮', '😢', '🔥'];

  forwardModalOpen = false;
  forwardMessage: GroupMessage | null = null;
  forwardSearch = '';
  forwardConversations: Conversation[] = [];
  forwardGroups: Group[] = [];

  groupInfoOpen = false;
  editName = '';
  editDescription = '';
  editPicture = '';

  memberSearch = '';
  memberSearchResults: User[] = [];

  currentUsername: string | null = null;

  isRecording = false;
  recordingSeconds = 0;
  private mediaRecorder: MediaRecorder | null = null;
  private audioChunks: Blob[] = [];
  private recordingTimer: any = null;

  constructor(
    private groupService: GroupService,
    private groupReactionService: GroupReactionService,
    private userService: UserService,
    private authService: AuthService,
    private conversationService: ConversationService,
    private messageService: MessageService,
    private voiceService: VoiceService,
    private websocketService: WebsocketService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.websocketService.groupMessage$.subscribe(({ groupId, message }: { groupId: number; message: GroupMessage }) => {
      if (this.activeGroup?.id === groupId) {
        const alreadyExists = this.messages.some(m => m.id === message.id);
        if (!alreadyExists) {
          this.messages.push(message);
          this.cdr.detectChanges();
        }
      }
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['activeGroup']) {
      const previousGroupId = changes['activeGroup'].previousValue?.id;

      if (previousGroupId && previousGroupId !== this.activeGroup?.id) {
        this.websocketService.unsubscribeFromGroup(previousGroupId);
      }

      if (this.activeGroup) {
        const isDifferentGroup = previousGroupId !== this.activeGroup.id;

        this.currentUsername = this.authService.getUsername();
        this.openPickerId = null;

        this.websocketService.subscribeToGroup(this.activeGroup.id);

        if (isDifferentGroup) {
          this.replyingTo = null;
          this.groupInfoOpen = false;
          this.resetEditFields();
          this.loadMessages();
        } else {
          this.resetEditFields();
        }
      }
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
    this.openReactionId = null;
  }

  openReactionPicker(msgId: number): void {
    this.openReactionId = this.openReactionId === msgId ? null : msgId;
    this.openPickerId = null;
  }

  closePicker(): void {
    this.openPickerId = null;
    this.openReactionId = null;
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
        const alreadyExists = this.messages.some(m => m.id === message.id);
        if (!alreadyExists) {
          this.messages.push(message);
        }
        this.newMessageText = '';
        this.replyingTo = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  async startRecording(): Promise<void> {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      this.audioChunks = [];
      this.mediaRecorder = new MediaRecorder(stream);

      this.mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) {
          this.audioChunks.push(event.data);
        }
      };

      this.mediaRecorder.onstop = () => {
        stream.getTracks().forEach(track => track.stop());
      };

      this.mediaRecorder.start();
      this.isRecording = true;
      this.recordingSeconds = 0;
      this.recordingTimer = setInterval(() => {
        this.recordingSeconds++;
        this.cdr.detectChanges();
      }, 1000);
      this.cdr.detectChanges();
    } catch (err: any) {
      console.error('Ne mogu da pristupim mikrofonu:', err);
      alert('Pristup mikrofonu je odbijen ili nije dostupan.');
    }
  }

  cancelRecording(): void {
    if (this.mediaRecorder && this.isRecording) {
      this.mediaRecorder.onstop = () => {
        this.mediaRecorder?.stream.getTracks().forEach(track => track.stop());
      };
      this.mediaRecorder.stop();
    }
    this.resetRecordingState();
  }

  stopAndSendRecording(): void {
    if (!this.mediaRecorder || !this.isRecording || !this.activeGroup) return;

    const groupId = this.activeGroup.id;
    const durationSeconds = this.recordingSeconds;

    this.mediaRecorder.onstop = () => {
      this.mediaRecorder?.stream.getTracks().forEach(track => track.stop());

      const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' });

      this.voiceService.upload(audioBlob, durationSeconds, undefined, groupId).subscribe({
        next: (voiceMsg: VoiceMessageUploadResponse) => {
          this.groupService.sendMessage(
            groupId,
            '🎤 Glasovna poruka',
            undefined,
            false,
            voiceMsg.id,
            voiceMsg.durationSeconds
          ).subscribe({
            next: (message) => {
              const alreadyExists = this.messages.some(m => m.id === message.id);
              if (!alreadyExists) {
                this.messages.push(message);
              }
              this.cdr.detectChanges();
            },
            error: (err: any) => console.error(err)
          });
        },
        error: (err: any) => console.error('Upload glasovne poruke nije uspeo:', err)
      });
    };

    this.mediaRecorder.stop();
    this.resetRecordingState();
  }

  private resetRecordingState(): void {
    this.isRecording = false;
    this.recordingSeconds = 0;
    if (this.recordingTimer) {
      clearInterval(this.recordingTimer);
      this.recordingTimer = null;
    }
    this.cdr.detectChanges();
  }

  getVoiceStreamUrl(voiceMessageId: string): string {
    return this.voiceService.getStreamUrl(voiceMessageId);
  }

  react(msg: GroupMessage, emoji: string): void {
    this.groupReactionService.toggleReaction(msg.id, emoji).subscribe({
      next: (reactions) => {
        msg.reactions = reactions;
        this.openPickerId = null;
        this.openReactionId = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  forward(msg: GroupMessage): void {
    this.openPickerId = null;
    this.openForwardModal(msg);
  }

  openForwardModal(msg: GroupMessage): void {
    this.forwardMessage = msg;
    this.forwardModalOpen = true;
    this.forwardSearch = '';
    this.loadForwardTargets();
  }

  closeForwardModal(): void {
    this.forwardModalOpen = false;
    this.forwardMessage = null;
    this.forwardSearch = '';
    this.cdr.detectChanges();
  }

  private loadForwardTargets(): void {
    this.conversationService.getMyConversations().subscribe({
      next: (data) => {
        this.forwardConversations = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });

    this.groupService.getMyGroups().subscribe({
      next: (data) => {
        this.forwardGroups = data.filter(g => g.id !== this.activeGroup?.id);
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  getOtherUser(conv: Conversation): UserPublicProfile {
    return conv.user1.username === this.currentUsername ? conv.user2 : conv.user1;
  }

  get filteredForwardItems(): { type: 'conversation' | 'group'; id: number; name: string; picture: string; initials: string }[] {
    const convItems = this.forwardConversations.map(conv => {
      const other = this.getOtherUser(conv);
      return {
        type: 'conversation' as const,
        id: conv.id,
        name: `${other.firstName} ${other.lastName}`,
        picture: other.profilePicture || '',
        initials: `${other.firstName[0] ?? ''}${other.lastName[0] ?? ''}`.toUpperCase()
      };
    });

    const groupItems = this.forwardGroups.map(group => ({
      type: 'group' as const,
      id: group.id,
      name: group.name,
      picture: group.picture || '',
      initials: group.name[0]?.toUpperCase() ?? ''
    }));

    const all = [...convItems, ...groupItems];
    const q = this.forwardSearch.toLowerCase().trim();
    if (!q) return all;
    return all.filter(item => item.name.toLowerCase().includes(q));
  }

  forwardToItem(item: { type: 'conversation' | 'group'; id: number }): void {
    if (!this.forwardMessage) return;

    if (this.forwardMessage.voiceMessageId) {
      this.forwardVoiceMessage(item);
      return;
    }

    const content = this.forwardMessage.content;

    if (item.type === 'conversation') {
      this.messageService.sendMessage(item.id, content, undefined, true).subscribe({
        next: () => {
          this.closeForwardModal();
          this.forwardCompleted.emit();
        },
        error: (err: any) => console.error(err)
      });
    } else {
      this.groupService.sendMessage(item.id, content, undefined, true).subscribe({
        next: () => {
          if (item.id === this.activeGroup?.id) this.loadMessages();
          this.closeForwardModal();
          this.forwardCompleted.emit();
        },
        error: (err: any) => console.error(err)
      });
    }
  }

  private forwardVoiceMessage(item: { type: 'conversation' | 'group'; id: number }): void {
    if (!this.forwardMessage?.voiceMessageId) return;

    const targetReceiverUsername = item.type === 'conversation'
      ? this.getOtherUser(this.forwardConversations.find(c => c.id === item.id)!).username
      : undefined;
    const targetGroupId = item.type === 'group' ? item.id : undefined;

    this.voiceService.clone(this.forwardMessage.voiceMessageId, targetReceiverUsername, targetGroupId).subscribe({
      next: (cloned: VoiceMessageUploadResponse) => {
        if (item.type === 'conversation') {
          this.messageService.sendMessage(item.id, '🎤 Glasovna poruka', undefined, true, cloned.id, cloned.durationSeconds).subscribe({
            next: () => {
              this.closeForwardModal();
              this.forwardCompleted.emit();
            },
            error: (err: any) => console.error(err)
          });
        } else {
          this.groupService.sendMessage(item.id, '🎤 Glasovna poruka', undefined, true, cloned.id, cloned.durationSeconds).subscribe({
            next: () => {
              if (item.id === this.activeGroup?.id) this.loadMessages();
              this.closeForwardModal();
              this.forwardCompleted.emit();
            },
            error: (err: any) => console.error(err)
          });
        }
      },
      error: (err: any) => console.error('Prosledjivanje glasovne poruke nije uspelo:', err)
    });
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

  deleteMessage(msg: GroupMessage): void {
    if (!confirm('Da li sigurno želite da obrišete ovu poruku?')) return;

    this.groupService.deleteMessage(msg.id).subscribe({
      next: () => {
        this.messages = this.messages.filter(m => m.id !== msg.id);
        this.openPickerId = null;
        this.cdr.detectChanges();
      },
      error: (err: any) => console.error(err)
    });
  }

  deleteGroup(): void {
    if (!this.activeGroup || !this.isAdmin) return;
    if (!confirm(`Da li sigurno želite da obrišete grupu "${this.activeGroup.name}"? Ova akcija je nepovratna za sve članove.`)) return;

    this.groupService.deleteGroup(this.activeGroup.id).subscribe({
      next: () => {
        this.groupLeft.emit();
      },
      error: (err: any) => console.error(err)
    });
  }
}
