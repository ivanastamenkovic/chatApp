import { User } from './user.model';
import { Reaction } from './message.model';

export type GroupRole = 'ADMIN' | 'MEMBER';

export interface GroupMember {
  userId: number;
  username: string;
  firstName: string;
  lastName: string;
  profilePicture: string | null;
  role: GroupRole;
}

export interface Group {
  id: number;
  name: string;
  description: string | null;
  picture: string | null;
  inviteCode: string | null;
  createdAt: string;
  lastMessageAt: string | null;
  members: GroupMember[];
  myRole: GroupRole;
}

export interface GroupMessage {
  id: number;
  content: string;
  sentAt: string;
  sender: User | null;
  system: boolean;
  starred: boolean;
  forwarded: boolean;
  reactions: Reaction[];
  replyTo: {
    id: number;
    content: string;
    senderFirstName: string;
    senderLastName: string;
  } | null;
  groupId?: number;
  groupName?: string;
  voiceMessageId?: string | null;
  voiceDurationSeconds?: number | null;
}

export interface GroupMessageWithContext extends GroupMessage {
  groupId: number;
  groupName: string;
}
