import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService, DEMO_ACCOUNT } from '../core/auth.service';
import { LogoComponent } from '../shared/logo.component';
import { apiErrorMessage } from '../shared/api-error';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, LogoComponent],
  templateUrl: './login.component.html',
  styleUrl: './auth-layout.scss'
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Paramètres de requête liés par le routeur (withComponentInputBinding). */
  readonly returnUrl = input<string>();
  readonly expired = input<string>();

  readonly demo = DEMO_ACCOUNT;
  readonly submitting = signal(false);
  readonly error = signal<string | null>(null);

  readonly form = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  fillDemo(): void {
    this.form.setValue({ ...DEMO_ACCOUNT });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.error.set(null);
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl(this.safeReturnUrl()),
      error: err => {
        this.submitting.set(false);
        this.error.set(apiErrorMessage(err, 'Connexion impossible.'));
      }
    });
  }

  private safeReturnUrl(): string {
    const url = this.returnUrl();
    return url && url.startsWith('/app') ? url : '/app/dashboard';
  }
}
