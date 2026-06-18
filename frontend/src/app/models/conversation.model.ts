import { User } from './user.model';

export interface Conversation {
  id: number;
  user1: User;
  user2: User;
  createdAt: string;
  lastMessageAt: string | null;
  unreadCount?: number;
}
