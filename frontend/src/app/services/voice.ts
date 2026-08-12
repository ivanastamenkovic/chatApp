import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { VoiceMessageUploadResponse } from '../models/voice-message.model';

@Injectable({ providedIn: 'root' })
export class VoiceService {
  private apiUrl = `${environment.voiceApiUrl}/api/voice`;

  constructor(private http: HttpClient) {}

  upload(
    audioBlob: Blob,
    durationSeconds: number,
    receiverUsername?: string,
    groupId?: number
  ): Observable<VoiceMessageUploadResponse> {
    const formData = new FormData();
    formData.append('file', audioBlob, `voice-${Date.now()}.webm`);
    formData.append('durationSeconds', String(durationSeconds));
    if (receiverUsername) {
      formData.append('receiverUsername', receiverUsername);
    }
    if (groupId) {
      formData.append('groupId', String(groupId));
    }

    return this.http.post<VoiceMessageUploadResponse>(`${this.apiUrl}/upload`, formData);
  }

  delete(voiceMessageId: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${voiceMessageId}`);
  }

  getStreamUrl(voiceMessageId: string): string {
    const token = localStorage.getItem('token');
    return `${this.apiUrl}/${voiceMessageId}/stream?token=${encodeURIComponent(token ?? '')}`;
  }

  clone(voiceMessageId: string, receiverUsername?: string, groupId?: number): Observable<VoiceMessageUploadResponse> {
    const params = new URLSearchParams();
    if (receiverUsername) params.set('receiverUsername', receiverUsername);
    if (groupId) params.set('groupId', String(groupId));
    const query = params.toString() ? `?${params.toString()}` : '';
    return this.http.post<VoiceMessageUploadResponse>(`${this.apiUrl}/${voiceMessageId}/clone${query}`, {});
  }
}
