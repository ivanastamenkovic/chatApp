import { Conversation } from '../models/conversation.model';
import { UserPublicProfile } from '../models/user.model';

export function getOtherParticipant(conversation: Conversation, currentUsername: string | null): UserPublicProfile {
  return conversation.user1.username === currentUsername
    ? conversation.user2
    : conversation.user1;
}
