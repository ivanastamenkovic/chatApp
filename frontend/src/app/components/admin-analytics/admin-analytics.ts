import { Component, OnInit, ViewChild, ElementRef, ChangeDetectorRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../services/analytics';
import { AnalyticsGranularity, AnalyticsSummary } from '../../models/analytics.model';

Chart.register(...registerables);

@Component({
  selector: 'app-admin-analytics',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './admin-analytics.html',
  styleUrl: './admin-analytics.scss'
})
export class AdminAnalytics implements OnInit, AfterViewInit {
  @ViewChild('trendCanvas') trendCanvas!: ElementRef<HTMLCanvasElement>;

  startDate: string = '';
  endDate: string = '';
  granularity: AnalyticsGranularity = 'DAY';

  summary: AnalyticsSummary | null = null;
  loading = false;
  errorMessage = '';

  private chart: Chart | null = null;
  private viewReady = false;

  constructor(
    private analyticsService: AnalyticsService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const today = new Date();
    const monthAgo = new Date();
    monthAgo.setDate(today.getDate() - 30);

    this.endDate = this.toDateInputValue(today);
    this.startDate = this.toDateInputValue(monthAgo);
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.loadAnalytics();
  }

  private toDateInputValue(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  loadAnalytics(): void {
    if (!this.startDate || !this.endDate) return;

    if (new Date(this.startDate) > new Date(this.endDate)) {
      this.errorMessage = 'Početni datum ne može biti posle krajnjeg datuma.';
      this.cdr.detectChanges();
      return;
    }

    this.errorMessage = '';
    this.loading = true;

    this.analyticsService.getAnalytics(this.startDate, this.endDate, this.granularity).subscribe({
      next: (data) => {
        this.summary = data;
        this.loading = false;
        this.cdr.detectChanges();
        if (this.viewReady) {
          this.renderChart();
        }
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Greška prilikom učitavanja analitike.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  onFiltersChanged(): void {
    this.loadAnalytics();
  }

  private renderChart(): void {
    if (!this.summary || !this.trendCanvas) return;

    const labels = this.summary.timeSeries.map(p => p.label);
    const data = this.summary.timeSeries.map(p => p.messageCount);

    if (this.chart) {
      this.chart.destroy();
      this.chart = null;
    }

    this.chart = new Chart(this.trendCanvas.nativeElement, {
      type: 'line',
      data: {
        labels,
        datasets: [{
          label: 'Broj poruka',
          data,
          borderColor: '#4f46e5',
          backgroundColor: 'rgba(79, 70, 229, 0.15)',
          tension: 0.3,
          fill: true
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: {
          y: {
            beginAtZero: true,
            ticks: { precision: 0 }
          }
        },
        plugins: {
          legend: { display: false }
        }
      }
    });
  }

  getUserFullName(user: { firstName: string; lastName: string }): string {
    return `${user.firstName} ${user.lastName}`.trim();
  }
}
