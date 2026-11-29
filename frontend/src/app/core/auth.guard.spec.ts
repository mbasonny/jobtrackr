import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { authGuard } from './auth.guard';
import { guestGuard } from './guest.guard';
import { AuthService } from './auth.service';

describe('authGuard / guestGuard', () => {
  let authenticated = false;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { isAuthenticated: () => authenticated } }
      ]
    });
  });

  const runAuth = () => TestBed.runInInjectionContext(() =>
    authGuard({} as ActivatedRouteSnapshot, { url: '/app/applications' } as RouterStateSnapshot));
  const runGuest = () => TestBed.runInInjectionContext(() =>
    guestGuard({} as ActivatedRouteSnapshot, { url: '/login' } as RouterStateSnapshot));

  it('laisse passer un utilisateur connecté', () => {
    authenticated = true;
    expect(runAuth()).toBeTrue();
  });

  it('redirige vers /login avec returnUrl sans session', () => {
    authenticated = false;
    const result = runAuth() as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(result)).toBe('/login?returnUrl=%2Fapp%2Fapplications');
  });

  it('renvoie un utilisateur connecté vers le tableau de bord depuis /login', () => {
    authenticated = true;
    const result = runGuest() as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(result)).toBe('/app/dashboard');
  });
});
