export interface VoiceMessageUploadResponse {
  id: string;
  senderUsername: string;
  receiverUsername: string | null;
  groupId: number | null;
  durationSeconds: number;
  fileSizeBytes: number;
  createdAt: string;
  streamUrl: string;
}
