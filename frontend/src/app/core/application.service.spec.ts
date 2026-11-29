import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApplicationService } from './application.service';

describe('ApplicationService', () => {
  let service: ApplicationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(ApplicationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('transmet le filtre de statut et la recherche en paramètres', () => {
    service.list({ status: 'ENTRETIEN', q: '  java ' }).subscribe();
    const req = httpMock.expectOne(r => r.url === '/api/applications');
    expect(req.request.params.get('status')).toBe('ENTRETIEN');
    expect(req.request.params.get('q')).toBe('java');
    req.flush([]);
  });

  it('n’envoie aucun paramètre sans filtre', () => {
    service.list().subscribe();
    const req = httpMock.expectOne('/api/applications');
    expect(req.request.params.keys().length).toBe(0);
    req.flush([]);
  });

  it('appelle les bons verbes HTTP pour le CRUD et les statistiques', () => {
    service.create({ company: 'Sahel Pay', position: 'Dev', appliedDate: '2026-01-10' }).subscribe();
    expect(httpMock.expectOne({ method: 'POST', url: '/api/applications' })).toBeTruthy();

    service.update('42', { status: 'OFFRE' }).subscribe();
    expect(httpMock.expectOne({ method: 'PUT', url: '/api/applications/42' }).request.body).toEqual({ status: 'OFFRE' });

    service.delete('42').subscribe();
    expect(httpMock.expectOne({ method: 'DELETE', url: '/api/applications/42' })).toBeTruthy();

    service.stats().subscribe();
    expect(httpMock.expectOne({ method: 'GET', url: '/api/applications/stats' })).toBeTruthy();
  });
});
