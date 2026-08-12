import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Message } from '../models/message.model';

@Injectable({
  providedIn: 'root'
})
export class MessageService {
  private apiUrl = `${environment.apiUrl}/api/messages`;

  constructor(private http: HttpClient) {}

  getMessages(conversationId: number): Observable<Message[]> {
    return this.http.get<Message[]>(`${this.apiUrl}/${conversationId}`);
  }

  sendMessage(
    conversationId: number,
    content: string,
    replyToId?: number,
    forwarded = false,
    voiceMessageId?: string,
    voiceDurationSeconds?: number
  ): Observable<Message> {
    const params = new URLSearchParams();
    if (replyToId) params.set('replyToId', String(replyToId));
    if (forwarded) params.set('forwarded', 'true');
    if (voiceMessageId) params.set('voiceMessageId', voiceMessageId);
    if (voiceDurationSeconds) params.set('voiceDurationSeconds', String(voiceDurationSeconds));
    const query = params.toString() ? `?${params.toString()}` : '';
    return this.http.post<Message>(
      `${this.apiUrl}/send/${conversationId}${query}`,
      content,
      { headers: { 'Content-Type': 'text/plain' } }
    );
  }

  markAsRead(conversationId: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/read/${conversationId}`, {});
  }

  toggleStar(messageId: number): Observable<Message> {
    return this.http.put<Message>(`${this.apiUrl}/${messageId}/star`, {});
  }

  getStarredMessages(): Observable<Message[]> {
    return this.http.get<Message[]>(`${this.apiUrl}/starred`);
  }

  deleteMessage(messageId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${messageId}`);
  }
}
