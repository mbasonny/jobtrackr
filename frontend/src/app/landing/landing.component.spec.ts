import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { LandingComponent } from './landing.component';
import { AuthService, DEMO_ACCOUNT } from '../core/auth.service';

describe('LandingComponent', () => {
  let fixture: ComponentFixture<LandingComponent>;
  let auth: jasmine.SpyObj<AuthService>;

  beforeEach(async () => {
    auth = jasmine.createSpyObj<AuthService>('AuthService', ['loginAsDemo']);
    await TestBed.configureTestingModule({
      imports: [LandingComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }]
    }).compileComponents();
    fixture = TestBed.createComponent(LandingComponent);
    fixture.detectChanges();
  });

  it('affiche la proposition de valeur, les fonctionnalités et le compte démo', () => {
    const el: HTMLElement = fixture.nativeElement;
    expect(el.querySelector('h1')?.textContent).toContain('jusqu’à l’offre');
    expect(el.querySelectorAll('.feature').length).toBe(6);
    expect(el.querySelector('.demo-card')?.textContent).toContain(DEMO_ACCOUNT.email);
  });

  it('connecte le compte démo puis ouvre le tableau de bord', () => {
    const navigate = spyOn(TestBed.inject(Router), 'navigate').and.resolveTo(true);
    auth.loginAsDemo.and.returnValue(of({ token: 't', email: DEMO_ACCOUNT.email, fullName: 'Awa Nguema' }));

    fixture.componentInstance.tryDemo();

    expect(navigate).toHaveBeenCalledWith(['/app/dashboard']);
  });

  it('affiche une erreur si le backend est injoignable', () => {
    auth.loginAsDemo.and.returnValue(throwError(() => new HttpErrorResponse({ status: 0 })));

    fixture.componentInstance.tryDemo();
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('.demo-error')?.textContent).toContain('Serveur injoignable');
  });
});
