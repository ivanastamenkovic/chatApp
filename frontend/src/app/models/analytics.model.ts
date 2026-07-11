export type AnalyticsGranularity = 'DAY' | 'WEEK' | 'MONTH' | 'YEAR';

export interface TimeSeriesPoint {
  label: string;
  messageCount: number;
}

export interface TopUser {
  id: number;
  username: string;
  firstName: string;
  lastName: string;
  profilePicture: string | null;
  messageCount: number;
}

export interface TopGroup {
  id: number;
  name: string;
  picture: string | null;
  messageCount: number;
}

export interface AnalyticsSummary {
  totalUsers: number;
  activeUsers: number;
  totalMessages: number;
  totalGroups: number;
  topUsers: TopUser[];
  topGroups: TopGroup[];
  timeSeries: TimeSeriesPoint[];
}
