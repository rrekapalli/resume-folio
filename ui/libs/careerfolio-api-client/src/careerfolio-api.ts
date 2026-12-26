import { HttpClient } from '@angular/common/http';
import { Injectable, InjectionToken, NgZone, inject } from '@angular/core';
import { Observable } from 'rxjs';

export const CAREERFOLIO_API_BASE = new InjectionToken<string>('CAREERFOLIO_API_BASE', {
  factory: () => '/v1',
});

export function provideCareerFolioApiClient(config: { baseUrl?: string } = {}) {
  return [{ provide: CAREERFOLIO_API_BASE, useValue: config.baseUrl ?? '/v1' }];
}

@Injectable({ providedIn: 'root' })
export class CareerFolioApi {
  private readonly http = inject(HttpClient);
  private readonly base = inject(CAREERFOLIO_API_BASE);
  private readonly zone = inject(NgZone);

  get<T>(path: string): Observable<T> {
    return this.inZone(this.http.get<T>(`${this.base}${path}`, { withCredentials: true }));
  }

  post<T>(path: string, body: unknown = {}): Observable<T> {
    return this.inZone(this.http.post<T>(`${this.base}${path}`, body, { withCredentials: true }));
  }

  put<T>(path: string, body: unknown = {}): Observable<T> {
    return this.inZone(this.http.put<T>(`${this.base}${path}`, body, { withCredentials: true }));
  }

  delete<T>(path: string): Observable<T> {
    return this.inZone(this.http.delete<T>(`${this.base}${path}`, { withCredentials: true }));
  }

  upload<T>(path: string, file: File): Observable<T> {
    const data = new FormData();
    data.append('file', file);
    return this.inZone(this.http.post<T>(`${this.base}${path}`, data, { withCredentials: true }));
  }

  /** Fetch responses can complete outside Angular's zone, so views stay stale until the next click. */
  private inZone<T>(source: Observable<T>): Observable<T> {
    return new Observable<T>((observer) =>
      source.subscribe({
        next: (value) => this.zone.run(() => observer.next(value)),
        error: (error) => this.zone.run(() => observer.error(error)),
        complete: () => this.zone.run(() => observer.complete()),
      }),
    );
  }
}
