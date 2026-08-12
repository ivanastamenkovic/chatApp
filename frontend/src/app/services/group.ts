import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Group, GroupMessage } from '../models/group.model';

@Injectable({ providedIn: 'root' })
export class GroupService {
  private apiUrl = `${environment.apiUrl}/api/groups`;

  constructor(private http: HttpClient) {}

  getMyGroups(): Observable<Group[]> {
    return this.http.get<Group[]>(this.apiUrl);
  }

  getGroup(groupId: number): Observable<Group> {
    return this.http.get<Group>(`${this.apiUrl}/${groupId}`);
  }

  createGroup(data: {
    name: string;
    description: string;
    picture: string;
    memberIds: number[];
  }): Observable<Group> {
    return this.http.post<Group>(this.apiUrl, data);
  }

  updateGroup(groupId: number, data: {
    name?: string;
    description?: string;
    picture?: string;
  }): Observable<Group> {
    return this.http.put<Group>(`${this.apiUrl}/${groupId}`, data);
  }

  getMessages(groupId: number): Observable<GroupMessage[]> {
    return this.http.get<GroupMessage[]>(`${this.apiUrl}/${groupId}/messages`);
  }

  sendMessage(
    groupId: number,
    content: string,
    replyToId?: number,
    forwarded = false,
    voiceMessageId?: string,
    voiceDurationSeconds?: number
  ): Observable<GroupMessage> {
    const params = new URLSearchParams();
    if (replyToId) params.set('replyToId', String(replyToId));
    if (forwarded) params.set('forwarded', 'true');
    if (voiceMessageId) params.set('voiceMessageId', voiceMessageId);
    if (voiceDurationSeconds) params.set('voiceDurationSeconds', String(voiceDurationSeconds));
    const query = params.toString() ? `?${params.toString()}` : '';
    return this.http.post<GroupMessage>(
      `${this.apiUrl}/${groupId}/messages${query}`,
      content,
      { headers: { 'Content-Type': 'text/plain' } }
    );
  }

  toggleStar(messageId: number): Observable<GroupMessage> {
    return this.http.put<GroupMessage>(`${this.apiUrl}/messages/${messageId}/star`, {});
  }

  getStarredMessages(): Observable<GroupMessage[]> {
    return this.http.get<GroupMessage[]>(`${this.apiUrl}/messages/starred`);
  }

  addMember(groupId: number, memberId: number): Observable<Group> {
    return this.http.post<Group>(`${this.apiUrl}/${groupId}/members/${memberId}`, {});
  }

  removeMember(groupId: number, memberId: number): Observable<Group> {
    return this.http.delete<Group>(`${this.apiUrl}/${groupId}/members/${memberId}`);
  }

  setAdmin(groupId: number, memberId: number, makeAdmin: boolean): Observable<Group> {
    return this.http.put<Group>(
      `${this.apiUrl}/${groupId}/members/${memberId}/role?makeAdmin=${makeAdmin}`, {});
  }

  regenerateInviteCode(groupId: number): Observable<Group> {
    return this.http.post<Group>(`${this.apiUrl}/${groupId}/invite/regenerate`, {});
  }

  joinByCode(code: string): Observable<Group> {
    return this.http.post<Group>(`${this.apiUrl}/join/${code}`, {});
  }

  deleteMessage(messageId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/messages/${messageId}`);
  }

  deleteGroup(groupId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${groupId}`);
  }
}
