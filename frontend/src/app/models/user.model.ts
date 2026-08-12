export interface User {
  id: number;
  username: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  profilePicture: string | null;
  about: string | null;
  role: string;
  status: string;
  lastActivity: string | null;
  blockReason: string | null;
  blockedAt: string | null;
}

export interface UserSummary {
  id: number;
  username: string;
  firstName: string;
  lastName: string;
  role: string;
  status: string;
}

export interface UserPublicProfile extends UserSummary {
  profilePicture: string | null;
  about: string | null;
  lastActivity: string | null;
}
