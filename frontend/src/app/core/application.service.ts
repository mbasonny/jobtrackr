import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  ApplicationStatus, CreateApplicationPayload, JobApplication, Stats, UpdateApplicationPayload
} from './model';

export interface ApplicationFilter {
  status?: ApplicationStatus | null;
  q?: string | null;
}

/** Client HTTP de l'API /api/applications. */
@Injectable({ providedIn: 'root' })
export class ApplicationService {
  private readonly baseUrl = `${environment.apiUrl}/applications`;

  constructor(private readonly http: HttpClient) {}

  list(filter: ApplicationFilter = {}): Observable<JobApplication[]> {
    let params = new HttpParams();
    if (filter.status) params = params.set('status', filter.status);
    if (filter.q?.trim()) params = params.set('q', filter.q.trim());
    return this.http.get<JobApplication[]>(this.baseUrl, { params });
  }

  stats(): Observable<Stats> {
    return this.http.get<Stats>(`${this.baseUrl}/stats`);
  }

  create(payload: CreateApplicationPayload): Observable<JobApplication> {
    return this.http.post<JobApplication>(this.baseUrl, payload);
  }

  update(id: string, payload: UpdateApplicationPayload): Observable<JobApplication> {
    return this.http.put<JobApplication>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
