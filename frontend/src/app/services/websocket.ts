import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Subject } from 'rxjs';
import { Message } from '../models/message.model';
import { GroupMessage } from '../models/group.model';

@Injectable({ providedIn: 'root' })
export class WebsocketService {
  private client: Client | null = null;
  private connected = false;

  private groupSubscriptions = new Map<number, StompSubscription>();

  personalMessage$ = new Subject<Message>();
  groupMessage$ = new Subject<{ groupId: number; message: GroupMessage }>();

  connect(): void {
    if (this.client && this.connected) return;

    const token = localStorage.getItem('token');
    if (!token) return;

    this.client = new Client({
      webSocketFactory: () => new SockJS(`${environment.apiUrl}/ws`),
      connectHeaders: {
        Authorization: `Bearer ${token}`
      },
      reconnectDelay: 5000,
      onConnect: () => {
        this.connected = true;
        this.subscribePersonal();
      },
      onDisconnect: () => {
        this.connected = false;
      },
      onStompError: (frame) => {
        console.error('STOMP greska:', frame.headers['message'], frame.body);
      }
    });

    this.client.activate();
  }

  disconnect(): void {
    this.groupSubscriptions.forEach(sub => sub.unsubscribe());
    this.groupSubscriptions.clear();
    this.client?.deactivate();
    this.connected = false;
  }

  private subscribePersonal(): void {
    this.client?.subscribe('/user/queue/messages', (msg: IMessage) => {
      const parsed: Message = JSON.parse(msg.body);
      this.personalMessage$.next(parsed);
    });
  }

  subscribeToGroup(groupId: number): void {
    if (!this.client || !this.connected || this.groupSubscriptions.has(groupId)) return;

    const sub = this.client.subscribe(`/topic/group.${groupId}`, (msg: IMessage) => {
      const parsed: GroupMessage = JSON.parse(msg.body);
      this.groupMessage$.next({ groupId, message: parsed });
    });

    this.groupSubscriptions.set(groupId, sub);
  }

  unsubscribeFromGroup(groupId: number): void {
    const sub = this.groupSubscriptions.get(groupId);
    if (sub) {
      sub.unsubscribe();
      this.groupSubscriptions.delete(groupId);
    }
  }
}
