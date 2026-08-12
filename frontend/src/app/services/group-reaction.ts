import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Reaction } from '../models/message.model';

@Injectable({ providedIn: 'root' })
export class GroupReactionService {
  private apiUrl = `${environment.apiUrl}/api/group-reactions`;

  constructor(private http: HttpClient) {}

  toggleReaction(messageId: number, emoji: string): Observable<Reaction[]> {
    return this.http.post<Reaction[]>(`${this.apiUrl}/${messageId}`, emoji);
  }
}
