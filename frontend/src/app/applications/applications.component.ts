import { Component, DestroyRef, OnInit, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { Subject, debounceTime, distinctUntilChanged, switchMap, tap, catchError, of, startWith, map } from 'rxjs';
import { ApplicationService } from '../core/application.service';
import { ApplicationStatus, JobApplication, STATUSES } from '../core/model';
import { StatusLabelPipe } from '../shared/status-label.pipe';
import { ApplicationFormComponent } from './application-form.component';
import { apiErrorMessage } from '../shared/api-error';

interface Query { status: ApplicationStatus | null; q: string; }

@Component({
  selector: 'app-applications',
  standalone: true,
  imports: [DatePipe, StatusLabelPipe, ApplicationFormComponent],
  templateUrl: './applications.component.html',
  styleUrl: './applications.component.scss'
})
export class ApplicationsComponent implements OnInit {
  private readonly api = inject(ApplicationService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  /** Paramètres de requête (?status=ENTRETIEN, ?new=1). */
  readonly status = input<string>();
  readonly new = input<string>();

  readonly statuses = STATUSES;
  readonly items = signal<JobApplication[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly activeStatus = signal<ApplicationStatus | null>(null);
  readonly search = signal('');
  readonly editing = signal<JobApplication | null>(null);
  readonly formOpen = signal(false);
  readonly toDelete = signal<JobApplication | null>(null);
  readonly toast = signal<string | null>(null);

  private readonly query$ = new Subject<Query>();
  private readonly search$ = new Subject<string>();

  ngOnInit(): void {
    const initial = this.statuses.includes(this.status() as ApplicationStatus) ? this.status() as ApplicationStatus : null;
    this.activeStatus.set(initial);
    if (this.new()) this.openCreate();

    // Recherche : on attend 250 ms de pause dans la saisie avant d'interroger l'API.
    this.search$.pipe(
      debounceTime(250),
      map(q => q.trim()),
      distinctUntilChanged(),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(() => this.reload());

    // switchMap annule la requête précédente si le filtre change entre-temps.
    this.query$.pipe(
      startWith<Query>({ status: initial, q: '' }),
      tap(() => this.loading.set(true)),
      switchMap(query => this.api.list(query).pipe(
        catchError(err => {
          this.error.set(apiErrorMessage(err));
          return of<JobApplication[]>([]);
        })
      )),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(list => {
      this.items.set(list);
      this.loading.set(false);
    });
  }

  setStatus(status: ApplicationStatus | null): void {
    this.activeStatus.set(status);
    this.router.navigate([], { queryParams: { status }, replaceUrl: true });
    this.reload();
  }

  onSearch(value: string): void {
    this.search.set(value);
    this.search$.next(value);
  }

  reload(): void {
    this.error.set(null);
    this.query$.next({ status: this.activeStatus(), q: this.search() });
  }

  openCreate(): void {
    this.editing.set(null);
    this.formOpen.set(true);
  }

  openEdit(item: JobApplication): void {
    this.editing.set(item);
    this.formOpen.set(true);
  }

  closeForm(): void {
    this.formOpen.set(false);
    this.editing.set(null);
    if (this.new()) this.router.navigate([], { queryParams: { new: null }, queryParamsHandling: 'merge', replaceUrl: true });
  }

  onSaved(item: JobApplication): void {
    const wasEdit = !!this.editing();
    this.closeForm();
    this.notify(wasEdit ? 'Candidature mise à jour.' : `Candidature chez ${item.company} ajoutée.`);
    this.reload();
  }

  changeStatus(item: JobApplication, status: string): void {
    this.api.update(item.id, { status: status as ApplicationStatus }).subscribe({
      next: updated => {
        this.notify(`${updated.company} : statut mis à jour.`);
        this.reload();
      },
      error: err => this.error.set(apiErrorMessage(err))
    });
  }

  confirmDelete(): void {
    const item = this.toDelete();
    if (!item) return;
    this.api.delete(item.id).subscribe({
      next: () => {
        this.toDelete.set(null);
        this.notify(`Candidature chez ${item.company} supprimée.`);
        this.reload();
      },
      error: err => {
        this.toDelete.set(null);
        this.error.set(apiErrorMessage(err));
      }
    });
  }

  private notify(message: string): void {
    this.toast.set(message);
    setTimeout(() => this.toast.set(null), 3000);
  }
}
