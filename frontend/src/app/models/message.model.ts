import { User } from './user.model';

export interface Message {
  id: number;
  content: string;
  sentAt: string;
  status: 'SENT' | 'DELIVERED' | 'READ';
  sender: User;
  starred: boolean;
  forwarded: boolean;
  reactions: Reaction[];
  replyTo: ReplyTo | null;
}

export interface Reaction {
  emoji: string;
  count: number;
  reactedByMe: boolean;
}

export interface ReplyTo {
  id: number;
  content: string;
  senderFirstName: string;
  senderLastName: string;
}
