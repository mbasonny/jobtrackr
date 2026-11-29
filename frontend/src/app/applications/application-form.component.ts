import { Component, OnInit, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApplicationService } from '../core/application.service';
import { JobApplication, STATUSES } from '../core/model';
import { StatusLabelPipe } from '../shared/status-label.pipe';
import { apiErrorMessage } from '../shared/api-error';

/** Formulaire de création / modification d'une candidature, affiché dans une boîte de dialogue. */
@Component({
  selector: 'app-application-form',
  standalone: true,
  imports: [ReactiveFormsModule, StatusLabelPipe],
  templateUrl: './application-form.component.html',
  styleUrl: './application-form.component.scss'
})
export class ApplicationFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApplicationService);

  /** Candidature à modifier ; absente en création. */
  readonly application = input<JobApplication | null>(null);
  readonly saved = output<JobApplication>();
  readonly cancelled = output<void>();

  readonly statuses = STATUSES;
  readonly today = new Date().toISOString().slice(0, 10);
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    company: ['', [Validators.required, Validators.maxLength(255)]],
    position: ['', [Validators.required, Validators.maxLength(255)]],
    url: ['', [Validators.maxLength(255), Validators.pattern(/^$|^https?:\/\/.+/)]],
    appliedDate: [this.today, [Validators.required]],
    status: this.fb.nonNullable.control<JobApplication['status']>('POSTULE'),
    notes: ['', [Validators.maxLength(2000)]]
  });

  get isEdit(): boolean {
    return !!this.application();
  }

  ngOnInit(): void {
    const a = this.application();
    if (a) {
      this.form.setValue({
        company: a.company, position: a.position, url: a.url ?? '', appliedDate: a.appliedDate,
        status: a.status, notes: a.notes ?? ''
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    const v = this.form.getRawValue();
    const existing = this.application();
    const request$ = existing
      ? this.api.update(existing.id, v)
      : this.api.create({ company: v.company, position: v.position, url: v.url || undefined,
                          notes: v.notes || undefined, appliedDate: v.appliedDate });
    request$.subscribe({
      next: result => {
        this.submitting.set(false);
        this.saved.emit(result);
      },
      error: err => {
        this.submitting.set(false);
        this.error.set(apiErrorMessage(err));
      }
    });
  }
}
