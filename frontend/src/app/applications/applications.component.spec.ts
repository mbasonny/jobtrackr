import { ComponentFixture, TestBed, fakeAsync, tick } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ApplicationsComponent } from './applications.component';
import { ApplicationService } from '../core/application.service';
import { JobApplication } from '../core/model';

describe('ApplicationsComponent', () => {
  let fixture: ComponentFixture<ApplicationsComponent>;
  let api: jasmine.SpyObj<ApplicationService>;
  const items: JobApplication[] = [
    { id: '1', company: 'Sahel Pay', position: 'Ingénieur API', status: 'POSTULE', appliedDate: '2026-01-10' }
  ];

  beforeEach(async () => {
    api = jasmine.createSpyObj<ApplicationService>('ApplicationService', ['list', 'update', 'delete', 'create']);
    api.list.and.returnValue(of(items));
    await TestBed.configureTestingModule({
      imports: [ApplicationsComponent],
      providers: [provideRouter([]), { provide: ApplicationService, useValue: api }]
    }).compileComponents();
    fixture = TestBed.createComponent(ApplicationsComponent);
  });

  it('charge et affiche les candidatures', () => {
    fixture.detectChanges();
    expect(api.list).toHaveBeenCalledWith({ status: null, q: '' });
    expect(fixture.nativeElement.querySelectorAll('tbody tr').length).toBe(1);
  });

  it('applique le filtre de statut reçu en paramètre de requête', () => {
    fixture.componentRef.setInput('status', 'ENTRETIEN');
    fixture.detectChanges();
    expect(api.list).toHaveBeenCalledWith({ status: 'ENTRETIEN', q: '' });
  });

  it('attend une pause dans la saisie avant de lancer la recherche', fakeAsync(() => {
    fixture.detectChanges();
    api.list.calls.reset();

    fixture.componentInstance.onSearch('sa');
    fixture.componentInstance.onSearch('sahel');
    tick(100);
    expect(api.list).not.toHaveBeenCalled();
    tick(250);
    expect(api.list).toHaveBeenCalledOnceWith({ status: null, q: 'sahel' });
  }));

  it('supprime après confirmation', () => {
    api.delete.and.returnValue(of(void 0));
    fixture.detectChanges();
    fixture.componentInstance.toDelete.set(items[0]);
    fixture.componentInstance.confirmDelete();
    expect(api.delete).toHaveBeenCalledWith('1');
    expect(fixture.componentInstance.toDelete()).toBeNull();
  });
});
