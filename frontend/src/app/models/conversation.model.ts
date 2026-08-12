import { UserPublicProfile } from './user.model';

export interface Conversation {
  id: number;
  user1: UserPublicProfile;
  user2: UserPublicProfile;
  createdAt: string;
  lastMessageAt: string | null;
  unreadCount?: number;
}
