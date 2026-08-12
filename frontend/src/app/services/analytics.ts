import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AnalyticsGranularity, AnalyticsSummary } from '../models/analytics.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsService {
  private apiUrl = `${environment.apiUrl}/api/admin/analytics`;

  constructor(private http: HttpClient) {}

  getAnalytics(startDate: string, endDate: string, granularity: AnalyticsGranularity): Observable<AnalyticsSummary> {
    const params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate)
      .set('granularity', granularity);

    return this.http.get<AnalyticsSummary>(this.apiUrl, { params });
  }
}
