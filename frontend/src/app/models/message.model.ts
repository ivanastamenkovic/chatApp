import { User } from './user.model';

export interface Reaction {
  emoji: string;
  count: number;
  reactedByMe: boolean;
}

export interface Message {
  id: number;
  content: string;
  sentAt: string;
  status: 'SENT' | 'DELIVERED' | 'READ';
  sender: User;
  starred: boolean;
  reactions: Reaction[];
}
