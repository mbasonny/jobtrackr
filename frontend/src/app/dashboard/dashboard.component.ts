import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApplicationService } from '../core/application.service';
import { AuthService } from '../core/auth.service';
import { ApplicationStatus, JobApplication, STATUSES, Stats } from '../core/model';
import { StatusLabelPipe } from '../shared/status-label.pipe';
import { apiErrorMessage } from '../shared/api-error';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink, DatePipe, StatusLabelPipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private readonly api = inject(ApplicationService);
  readonly auth = inject(AuthService);

  readonly statuses = STATUSES;
  readonly stats = signal<Stats | null>(null);
  readonly recent = signal<JobApplication[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  /** Part des candidatures ayant obtenu une réponse (entretien, refus ou offre). */
  readonly responseRate = computed(() => {
    const s = this.stats();
    if (!s || s.total === 0) return 0;
    return Math.round(((s.entretien + s.refuse + s.offre) / s.total) * 100);
  });

  readonly firstName = computed(() => (this.auth.currentUserName() ?? '').split(' ')[0]);

  ngOnInit(): void {
    forkJoin({ stats: this.api.stats(), list: this.api.list() }).subscribe({
      next: ({ stats, list }) => {
        this.stats.set(stats);
        this.recent.set(list.slice(0, 5));
        this.loading.set(false);
      },
      error: err => {
        this.error.set(apiErrorMessage(err));
        this.loading.set(false);
      }
    });
  }

  count(status: ApplicationStatus): number {
    const s = this.stats();
    if (!s) return 0;
    return s[status.toLowerCase() as keyof Stats];
  }

  share(status: ApplicationStatus): number {
    const total = this.stats()?.total ?? 0;
    return total ? (this.count(status) / total) * 100 : 0;
  }
}
