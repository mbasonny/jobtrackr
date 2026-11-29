import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { DashboardComponent } from './dashboard.component';
import { ApplicationService } from '../core/application.service';
import { AuthService } from '../core/auth.service';
import { signal } from '@angular/core';
import { JobApplication } from '../core/model';

describe('DashboardComponent', () => {
  const recent: JobApplication[] = [
    { id: '1', company: 'Maple Fintech Labs', position: 'Lead dev', status: 'OFFRE', appliedDate: '2026-01-02' },
    { id: '2', company: 'Boréal Logiciels', position: 'Dev Java', status: 'ENTRETIEN', appliedDate: '2026-01-05' }
  ];

  beforeEach(async () => {
    const api = jasmine.createSpyObj<ApplicationService>('ApplicationService', ['stats', 'list']);
    api.stats.and.returnValue(of({ postule: 4, entretien: 3, refuse: 2, offre: 1, total: 10 }));
    api.list.and.returnValue(of(recent));
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideRouter([]),
        { provide: ApplicationService, useValue: api },
        { provide: AuthService, useValue: { currentUserName: signal('Awa Nguema') } }
      ]
    }).compileComponents();
  });

  it('affiche les compteurs par statut et le taux de réponse', () => {
    const fixture = TestBed.createComponent(DashboardComponent);
    fixture.detectChanges();
    const el: HTMLElement = fixture.nativeElement;

    expect(fixture.componentInstance.responseRate()).toBe(60);
    expect(el.querySelector('.total b')?.textContent).toBe('10');
    expect(el.querySelector('.s-OFFRE b')?.textContent).toBe('1');
    expect(el.querySelectorAll('.recent li').length).toBe(2);
    expect(el.querySelector('h1')?.textContent).toContain('Bonjour Awa');
  });
});
