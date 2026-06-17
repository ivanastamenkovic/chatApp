import { User } from './user.model';

export interface Message {
  id: number;
  content: string;
  sentAt: string;
  status: 'SENT' | 'DELIVERED' | 'READ';
  sender: User;
  starred: boolean;
}
