import { UserSummary } from './user.model';

export interface Message {
  id: number;
  content: string;
  sentAt: string;
  status: string;
  sender: UserSummary | null;
  starred: boolean;
  forwarded: boolean;
  reactions: Reaction[];
  replyTo: ReplyTo | null;
  voiceMessageId: string | null;
  voiceDurationSeconds: number | null;
  conversationId: number;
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
