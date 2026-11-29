import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { LoginComponent } from './login.component';
import { AuthService, DEMO_ACCOUNT } from '../core/auth.service';

describe('LoginComponent', () => {
  let auth: jasmine.SpyObj<AuthService>;

  beforeEach(async () => {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['login']);
    auth.login.and.returnValue(of({ token: 't', email: DEMO_ACCOUNT.email, fullName: 'Awa' }));
    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }]
    }).compileComponents();
  });

  it('n’appelle pas l’API si le formulaire est invalide', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    fixture.detectChanges();
    fixture.componentInstance.submit();
    expect(auth.login).not.toHaveBeenCalled();
  });

  it('se connecte puis redirige vers une returnUrl interne uniquement', () => {
    const fixture = TestBed.createComponent(LoginComponent);
    const navigate = spyOn(TestBed.inject(Router), 'navigateByUrl').and.resolveTo(true);
    fixture.componentRef.setInput('returnUrl', 'https://evil.example.com');
    fixture.detectChanges();

    fixture.componentInstance.fillDemo();
    fixture.componentInstance.submit();

    expect(auth.login).toHaveBeenCalledWith({ ...DEMO_ACCOUNT });
    expect(navigate).toHaveBeenCalledWith('/app/dashboard');
  });
});
