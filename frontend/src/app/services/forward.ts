import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { MessageService } from './message';
import { GroupService } from './group';
import { VoiceService } from './voice';
import { VoiceMessageUploadResponse } from '../models/voice-message.model';

export type ForwardTarget = { type: 'conversation' | 'group'; id: number };

@Injectable({ providedIn: 'root' })
export class ForwardService {
  constructor(
    private messageService: MessageService,
    private groupService: GroupService,
    private voiceService: VoiceService
  ) {}

  forwardText(target: ForwardTarget, content: string): Observable<any> {
    return target.type === 'conversation'
      ? this.messageService.sendMessage(target.id, content, undefined, true)
      : this.groupService.sendMessage(target.id, content, undefined, true);
  }

  forwardVoice(target: ForwardTarget, voiceMessageId: string, receiverUsername: string | undefined): Observable<any> {
    const groupId = target.type === 'group' ? target.id : undefined;

    return this.voiceService.clone(voiceMessageId, receiverUsername, groupId).pipe(
      switchMap((cloned: VoiceMessageUploadResponse) =>
        target.type === 'conversation'
          ? this.messageService.sendMessage(target.id, '🎤 Glasovna poruka', undefined, true, cloned.id, cloned.durationSeconds)
          : this.groupService.sendMessage(target.id, '🎤 Glasovna poruka', undefined, true, cloned.id, cloned.durationSeconds)
      )
    );
  }
}
