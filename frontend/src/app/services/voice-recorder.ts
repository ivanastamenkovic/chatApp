import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class VoiceRecorderService {
  isRecording = false;
  recordingSeconds = 0;

  tick$ = new Subject<void>();

  private mediaRecorder: MediaRecorder | null = null;
  private audioChunks: Blob[] = [];
  private timer: any = null;

  async start(): Promise<void> {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    this.audioChunks = [];
    this.mediaRecorder = new MediaRecorder(stream);

    this.mediaRecorder.ondataavailable = (event) => {
      if (event.data.size > 0) {
        this.audioChunks.push(event.data);
      }
    };

    this.mediaRecorder.start();
    this.isRecording = true;
    this.recordingSeconds = 0;
    this.timer = setInterval(() => {
      this.recordingSeconds++;
      this.tick$.next();
    }, 1000);
    this.tick$.next();
  }

  cancel(): void {
    if (this.mediaRecorder && this.isRecording) {
      this.mediaRecorder.onstop = () => {
        this.mediaRecorder?.stream.getTracks().forEach(track => track.stop());
      };
      this.mediaRecorder.stop();
    }
    this.reset();
  }

  stopAndGetBlob(): Promise<{ blob: Blob; durationSeconds: number }> {
    return new Promise((resolve, reject) => {
      if (!this.mediaRecorder || !this.isRecording) {
        reject(new Error('Recording is not active.'));
        return;
      }

      const durationSeconds = this.recordingSeconds;

      this.mediaRecorder.onstop = () => {
        this.mediaRecorder?.stream.getTracks().forEach(track => track.stop());
        const blob = new Blob(this.audioChunks, { type: 'audio/webm' });
        resolve({ blob, durationSeconds });
      };

      this.mediaRecorder.stop();
      this.reset();
    });
  }

  private reset(): void {
    this.isRecording = false;
    this.recordingSeconds = 0;
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
    this.tick$.next();
  }
}
