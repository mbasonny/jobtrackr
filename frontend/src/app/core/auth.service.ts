import { Injectable, computed, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { AuthResponse, LoginPayload, RegisterPayload } from './model';
import { environment } from '../../environments/environment';

const TOKEN_KEY = 'jobtrackr_token';
const USER_KEY = 'jobtrackr_user';
const NAME_KEY = 'jobtrackr_name';

/** Compte de démonstration créé par le backend (données fictives). */
export const DEMO_ACCOUNT = { email: 'demo@jobtrackr.dev', password: 'Demo1234!' } as const;

@Injectable({ providedIn: 'root' })
export class AuthService {

  readonly currentUserEmail = signal<string | null>(localStorage.getItem(USER_KEY));
  readonly currentUserName = signal<string | null>(localStorage.getItem(NAME_KEY));
  readonly initials = computed(() => {
    const name = this.currentUserName() ?? this.currentUserEmail() ?? '';
    return name.split(/[\s@.]+/).filter(Boolean).slice(0, 2).map(p => p[0]!.toUpperCase()).join('');
  });

  constructor(private readonly http: HttpClient) {}

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/register`, payload)
      .pipe(tap(res => this.persistSession(res)));
  }

  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/login`, payload)
      .pipe(tap(res => this.persistSession(res)));
  }

  loginAsDemo(): Observable<AuthResponse> {
    return this.login({ ...DEMO_ACCOUNT });
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    localStorage.removeItem(NAME_KEY);
    this.currentUserEmail.set(null);
    this.currentUserName.set(null);
  }

  getToken(): string | null {
    const token = localStorage.getItem(TOKEN_KEY);
    if (token && AuthService.isExpired(token)) {
      this.logout();
      return null;
    }
    return token;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  private persistSession(res: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, res.token);
    localStorage.setItem(USER_KEY, res.email);
    localStorage.setItem(NAME_KEY, res.fullName);
    this.currentUserEmail.set(res.email);
    this.currentUserName.set(res.fullName);
  }

  /** Lit la date d'expiration (exp) du JWT sans vérifier la signature (rôle du backend). */
  static isExpired(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
      return typeof payload.exp === 'number' && payload.exp * 1000 < Date.now();
    } catch {
      return false;
    }
  }
}
