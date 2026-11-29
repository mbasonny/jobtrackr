import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { AuthService, DEMO_ACCOUNT } from './auth.service';
import { environment } from '../../environments/environment';

/** Construit un faux JWT (signature non vérifiée côté client) avec la date d'expiration voulue. */
function fakeJwt(expSecondsFromNow: number): string {
  const payload = btoa(JSON.stringify({ sub: 'awa@example.com', exp: Math.floor(Date.now() / 1000) + expSecondsFromNow }));
  return `header.${payload}.signature`;
}

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('devrait stocker le jeton, le courriel et le nom après une connexion réussie', () => {
    const token = fakeJwt(3600);
    service.login({ email: 'awa@example.com', password: 'secret123' }).subscribe();

    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    req.flush({ token, email: 'awa@example.com', fullName: 'Awa Nguema' });

    expect(service.getToken()).toBe(token);
    expect(service.isAuthenticated()).toBeTrue();
    expect(service.currentUserEmail()).toBe('awa@example.com');
    expect(service.initials()).toBe('AN');
  });

  it('devrait se connecter avec le compte de démonstration', () => {
    service.loginAsDemo().subscribe();
    const req = httpMock.expectOne(`${environment.apiUrl}/auth/login`);
    expect(req.request.body).toEqual({ ...DEMO_ACCOUNT });
    req.flush({ token: fakeJwt(60), email: DEMO_ACCOUNT.email, fullName: 'Awa Nguema' });
  });

  it('devrait considérer un jeton expiré comme une session terminée', () => {
    localStorage.setItem('jobtrackr_token', fakeJwt(-60));
    expect(service.isAuthenticated()).toBeFalse();
    expect(localStorage.getItem('jobtrackr_token')).toBeNull();
  });

  it('devrait effacer la session à la déconnexion', () => {
    localStorage.setItem('jobtrackr_token', fakeJwt(3600));
    service.logout();
    expect(service.isAuthenticated()).toBeFalse();
    expect(service.currentUserName()).toBeNull();
  });
});
