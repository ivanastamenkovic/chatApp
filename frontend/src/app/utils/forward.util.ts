import { Conversation } from '../models/conversation.model';
import { Group } from '../models/group.model';
import { getOtherParticipant } from './conversation.util';

export interface ForwardListItem {
  type: 'conversation' | 'group';
  id: number;
  name: string;
  picture: string;
  initials: string;
}

export function buildForwardItems(
  conversations: Conversation[],
  groups: Group[],
  currentUsername: string | null,
  searchQuery: string
): ForwardListItem[] {
  const convItems: ForwardListItem[] = conversations.map(conv => {
    const other = getOtherParticipant(conv, currentUsername);
    return {
      type: 'conversation',
      id: conv.id,
      name: `${other.firstName} ${other.lastName}`,
      picture: other.profilePicture || '',
      initials: `${other.firstName[0] ?? ''}${other.lastName[0] ?? ''}`.toUpperCase()
    };
  });

  const groupItems: ForwardListItem[] = groups.map(group => ({
    type: 'group',
    id: group.id,
    name: group.name,
    picture: group.picture || '',
    initials: group.name[0]?.toUpperCase() ?? ''
  }));

  const all = [...convItems, ...groupItems];
  const q = searchQuery.toLowerCase().trim();
  if (!q) return all;
  return all.filter(item => item.name.toLowerCase().includes(q));
}
