import {Component, OnInit, ChangeDetectorRef, OnDestroy} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ConversationService } from '../../services/conversation';
import { MessageService } from '../../services/message';
import { ReactionService } from '../../services/reaction';
import { UserService } from '../../services/user';
import { AuthService } from '../../services/auth';
import { Conversation } from '../../models/conversation.model';
import { Message } from '../../models/message.model';
import { User, UserPublicProfile } from '../../models/user.model';
import { GroupService } from '../../services/group';
import { Group } from '../../models/group.model';
import { CreateGroup } from '../create-group/create-group';
import { GroupChat } from '../group-chat/group-chat';
import { VoiceService } from '../../services/voice';
import {VoiceMessageUploadResponse} from '../../models/voice-message.model';
import { ActivatedRoute } from '@angular/router';
import { WebsocketService } from '../../services/websocket';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, CreateGroup, GroupChat],
  templateUrl: './chat.html',
  styleUrl: './chat.scss'
})
export class Chat implements OnInit, OnDestroy {
  conversations: Conversation[] = [];
  activeConversation: Conversation | null = null;
  messages: Message[] = [];
  newMessageText = '';

  messageSearchOpen = false;
  messageSearchQuery = '';

  searchQuery = '';
  searchResults: User[] = [];

  filterByPhoto = false;
  filterActivityDate: string = '';
  filterMessageDate: string = '';
  showActivityDatePicker = false;
  showMessageDatePicker = false;

  currentUsername: string | null = null;
  currentRole: string | null = '';

  currentUserPicture = '';
  currentUserFullName = '';
  currentUserInitials = '';
  currentUserAbout = '';
  profileMenuOpen = false;

  openPickerId: number | null = null;
  openReactionId: number | null = null;
  availableEmojis = ['👍', '❤️', '😂', '😮', '😢', '🔥'];

  replyingTo: Message | null = null;

  forwardModalOpen = false;
  forwardMessage: Message | null = null;
  forwardSearch = '';

  groups: Group[] = [];
  activeGroup: Group | null = null;
  showCreateGroupModal = false;

  isRecording = false;
  recordingSeconds = 0;
  private mediaRecorder: MediaRecorder | null = null;
  private audioChunks: Blob[] = [];
  private recordingTimer: any = null;

  constructor(
    private conversationService: ConversationService,
    private messageService: MessageService,
    private userService: UserService,
    private authService: AuthService,
    private reactionService: ReactionService,
    private groupService: GroupService,
    private voiceService: VoiceService,
    private router: Router,
    private route: ActivatedRoute,
    private websocketService: WebsocketService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.currentUsername = this.authService.getUsername();
    this.currentRole = localStorage.getItem('role');

    const firstName = localStorage.getItem('firstName') ?? '';
    const lastName = localStorage.getItem('lastName') ?? '';
    this.currentUserFullName = `${firstName} ${lastName}`.trim() || this.currentUsername || '';
    this.currentUserInitials = `${firstName[0] ?? ''}${lastName[0] ?? ''}`.toUpperCase();

    this.userService.getMyProfile().subscribe({
      next: (user) => {
        this.currentUserPicture = user.profilePicture ?? '';
        this.currentUserAbout = user.about ?? '';
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });

    this.loadConversations();
    this.loadGroups();
    this.handleQueryParams();

    this.websocketService.connect();
    this.websocketService.personalMessage$.subscribe(message => {
      this.handleIncomingMessage(message);
    });
  }

  ngOnDestroy(): void {
    this.websocketService.disconnect();
  }

  private handleQueryParams(): void {
    this.route.queryParams.subscribe(params => {
      const conversationId = params['conversationId'] ? Number(params['conversationId']) : null;
      const groupId = params['groupId'] ? Number(params['groupId']) : null;

      if (conversationId) {
        this.conversationService.getMyConversations().subscribe({
          next: (data) => {
            const conv = data.find(c => c.id === conversationId);
            if (conv) this.openConversation(conv);
          },
          error: (err: any) => console.error(err)
        });
      } else if (groupId) {
        this.groupService.getMyGroups().subscribe({
          next: (data) => {
            const group = data.find(g => g.id === groupId);
            if (group) this.openGroup(group);
          },
          error: (err: any) => console.error(err)
        });
      }
    });
  }

  private handleIncomingMessage(message: Message): void {
    const isForActiveConversation = this.activeConversation
      && (message as any).conversationId === this.activeConversation.id;

    if (isForActiveConversation) {
      const alreadyExists = this.messages.some(m => m.id === message.id);
      if (!alreadyExists) {
        this.messages.push(message);
      }
    }

    this.loadConversations();
    this.cdr.detectChanges();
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

  toggleProfileMenu(): void {
    this.profileMenuOpen = !this.profileMenuOpen;
  }

  loadConversations(): void {
    this.conversationService.getMyConversations().subscribe({
      next: (data) => {
        this.conversations = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  loadGroups(): void {
    this.groupService.getMyGroups().subscribe({
      next: (data) => {
        this.groups = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  getOtherUser(conversation: Conversation): UserPublicProfile {
    return conversation.user1.username === this.currentUsername
      ? conversation.user2
      : conversation.user1;
  }

  get filteredConversations(): Conversation[] {
    let result = this.conversations;

    if (this.filterByPhoto) {
      result = result.filter(conv => !!this.getOtherUser(conv).profilePicture);
    }

    if (this.filterActivityDate) {
      const selected = new Date(this.filterActivityDate);
      selected.setHours(0, 0, 0, 0);
      result = result.filter(conv => {
        const lastActivity = this.getOtherUser(conv).lastActivity;
        if (!lastActivity) return false;
        const activityDate = new Date(lastActivity);
        activityDate.setHours(0, 0, 0, 0);
        return activityDate >= selected;
      });
    }

    if (this.filterMessageDate) {
      const selected = new Date(this.filterMessageDate);
      selected.setHours(0, 0, 0, 0);
      result = result.filter(conv => {
        if (!conv.lastMessageAt) return false;
        const msgDate = new Date(conv.lastMessageAt);
        msgDate.setHours(0, 0, 0, 0);
        return msgDate >= selected;
      });
    }

    return result;
  }

  togglePhotoFilter(): void {
    this.filterByPhoto = !this.filterByPhoto;
  }

  toggleActivityDateFilter(): void {
    this.showActivityDatePicker = !this.showActivityDatePicker;
    if (!this.showActivityDatePicker) this.filterActivityDate = '';
  }

  clearActivityDateFilter(): void {
    this.filterActivityDate = '';
    this.showActivityDatePicker = false;
  }

  toggleMessageDateFilter(): void {
    this.showMessageDatePicker = !this.showMessageDatePicker;
    if (!this.showMessageDatePicker) this.filterMessageDate = '';
  }

  clearMessageDateFilter(): void {
    this.filterMessageDate = '';
    this.showMessageDatePicker = false;
  }

  applyFilters(): void {
    this.cdr.detectChanges();
  }

  openConversation(conversation: Conversation): void {
    this.activeGroup = null;
    if (this.activeConversation && this.activeConversation.id !== conversation.id) {
      this.messageService.markAsRead(this.activeConversation.id).subscribe();
    }

    this.activeConversation = conversation;
    conversation.unreadCount = 0;
    this.openPickerId = null;

    this.messageService.getMessages(conversation.id).subscribe({
      next: (data) => {
        this.messages = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  openGroup(group: Group): void {
    this.activeConversation = null;
    this.activeGroup = group;
    this.openPickerId = null;
    this.cdr.detectChanges();
  }

  setReply(msg: Message): void {
    this.replyingTo = msg;
    this.openPickerId = null;
  }

  cancelReply(): void {
    this.replyingTo = null;
  }

  sendMessage(): void {
    if (!this.newMessageText.trim() || !this.activeConversation) return;

    this.messageService.markAsRead(this.activeConversation.id).subscribe();

    this.messageService.sendMessage(
      this.activeConversation.id,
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
        this.loadConversations();
      },
      error: (err) => console.error(err)
    });
  }

  react(msg: Message, emoji: string): void {
    this.reactionService.toggleReaction(msg.id, emoji).subscribe({
      next: (reactions) => {
        msg.reactions = reactions;
        this.openPickerId = null;
        this.openReactionId = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  toggleStar(msg: Message): void {
    this.messageService.toggleStar(msg.id).subscribe({
      next: (updated) => {
        msg.starred = updated.starred;
        this.openPickerId = null;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  get filteredMessages(): Message[] {
    if (!this.messageSearchQuery.trim()) return this.messages;
    const q = this.messageSearchQuery.toLowerCase();
    return this.messages.filter(m => m.content.toLowerCase().includes(q));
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

  onSearch(): void {
    if (!this.searchQuery.trim()) {
      this.searchResults = [];
      this.cdr.detectChanges();
      return;
    }
    this.userService.searchUsers(this.searchQuery).subscribe({
      next: (data) => {
        this.searchResults = data;
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  startConversationWith(user: User): void {
    this.conversationService.startConversation(user.id).subscribe({
      next: (conversation) => {
        this.searchQuery = '';
        this.searchResults = [];
        this.loadConversations();
        this.openConversation(conversation);
        this.cdr.detectChanges();
      },
      error: (err) => console.error(err)
    });
  }

  get filteredForwardItems(): { type: 'conversation' | 'group'; id: number; name: string; picture: string; initials: string }[] {
    const convItems = this.conversations.map(conv => {
      const other = this.getOtherUser(conv);
      return {
        type: 'conversation' as const,
        id: conv.id,
        name: `${other.firstName} ${other.lastName}`,
        picture: other.profilePicture || '',
        initials: `${other.firstName[0] ?? ''}${other.lastName[0] ?? ''}`.toUpperCase()
      };
    });

    const groupItems = this.groups.map(group => ({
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

  openForwardModal(msg: Message): void {
    this.forwardMessage = msg;
    this.forwardModalOpen = true;
    this.forwardSearch = '';
    this.openPickerId = null;
  }

  closeForwardModal(): void {
    this.forwardModalOpen = false;
    this.forwardMessage = null;
    this.forwardSearch = '';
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
          this.loadConversations();
          this.loadGroups();
        },
        error: (err: any) => console.error(err)
      });
    } else {
      this.groupService.sendMessage(item.id, content, undefined, true).subscribe({
        next: () => {
          this.closeForwardModal();
          this.loadConversations();
          this.loadGroups();
        },
        error: (err: any) => console.error(err)
      });
    }
  }

  private forwardVoiceMessage(item: { type: 'conversation' | 'group'; id: number }): void {
    if (!this.forwardMessage?.voiceMessageId) return;

    const targetReceiverUsername = item.type === 'conversation'
      ? this.getOtherUser(this.conversations.find(c => c.id === item.id)!).username
      : undefined;
    const targetGroupId = item.type === 'group' ? item.id : undefined;

    this.voiceService.clone(this.forwardMessage.voiceMessageId, targetReceiverUsername, targetGroupId).subscribe({
      next: (cloned: VoiceMessageUploadResponse) => {
        if (item.type === 'conversation') {
          this.messageService.sendMessage(item.id, '🎤 Glasovna poruka', undefined, true, cloned.id, cloned.durationSeconds).subscribe({
            next: () => {
              this.closeForwardModal();
              this.loadConversations();
              this.loadGroups();
            },
            error: (err: any) => console.error(err)
          });
        } else {
          this.groupService.sendMessage(item.id, '🎤 Glasovna poruka', undefined, true, cloned.id, cloned.durationSeconds).subscribe({
            next: () => {
              this.closeForwardModal();
              this.loadConversations();
              this.loadGroups();
            },
            error: (err: any) => console.error(err)
          });
        }
      },
      error: (err: any) => console.error('Prosledjivanje glasovne poruke nije uspelo:', err)
    });
  }

  onForwardCompleted(): void {
    this.loadConversations();
    this.loadGroups();
  }

  openCreateGroupModal(): void {
    this.showCreateGroupModal = true;
  }

  onGroupCreated(group: Group): void {
    this.showCreateGroupModal = false;
    this.groupService.getMyGroups().subscribe({
      next: (data) => {
        this.groups = data;
        const created = data.find(g => g.id === group.id) ?? group;
        this.openGroup(created);
      },
      error: (err) => console.error(err)
    });
  }

  onGroupUpdated(group: Group): void {
    this.activeGroup = group;
    const idx = this.groups.findIndex(g => g.id === group.id);
    if (idx !== -1) this.groups[idx] = group;
    this.cdr.detectChanges();
  }

  trackByForwardItem(index: number, item: { type: 'conversation' | 'group'; id: number }): string {
    return `${item.type}-${item.id}`;
  }

  logout(): void {
    this.profileMenuOpen = false;
    this.authService.logout();
    this.router.navigate(['/login']);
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
    if (!this.mediaRecorder || !this.isRecording || !this.activeConversation) return;

    const conversationId = this.activeConversation.id;
    const durationSeconds = this.recordingSeconds;

    this.mediaRecorder.onstop = () => {
      this.mediaRecorder?.stream.getTracks().forEach(track => track.stop());

      const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' });
      const otherUser = this.getOtherUser(this.activeConversation!);

      this.voiceService.upload(audioBlob, durationSeconds, otherUser.username).subscribe({
        next: (voiceMsg) => {
          this.messageService.sendMessage(
            conversationId,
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
              this.loadConversations();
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

  deleteMessage(msg: Message): void {
    if (!confirm('Da li sigurno želite da obrišete ovu poruku?')) return;

    this.messageService.deleteMessage(msg.id).subscribe({
      next: () => {
        this.messages = this.messages.filter(m => m.id !== msg.id);
        this.openPickerId = null;
        this.cdr.detectChanges();
        this.loadConversations();
      },
      error: (err: any) => console.error(err)
    });
  }

  deleteConversation(): void {
    if (!this.activeConversation) return;
    if (!confirm('Da li sigurno želite da obrišete ceo razgovor? Ova akcija je nepovratna.')) return;

    this.conversationService.deleteConversation(this.activeConversation.id).subscribe({
      next: () => {
        this.conversations = this.conversations.filter(c => c.id !== this.activeConversation!.id);
        this.activeConversation = null;
        this.messages = [];
        this.cdr.detectChanges();
      },
      error: (err: any) => console.error(err)
    });
  }

  onGroupLeft(): void {
    if (this.activeGroup) {
      this.groups = this.groups.filter(g => g.id !== this.activeGroup!.id);
    }
    this.activeGroup = null;
    this.cdr.detectChanges();
  }
}
