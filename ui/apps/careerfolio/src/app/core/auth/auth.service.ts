import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PreferencesSyncService } from './preferences-sync.service';

export interface AuthUser {
  accountId: string;
  email: string;
  displayName: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly prefs = inject(PreferencesSyncService);

  readonly user = signal<AuthUser | null>(null);
  readonly ready = signal(!environment.authEnabled);
  readonly authenticated = signal(!environment.authEnabled);

  async bootstrap(): Promise<void> {
    if (!environment.authEnabled) {
      this.authenticated.set(true);
      this.ready.set(true);
      return;
    }
    try {
      const params = new URLSearchParams(window.location.search);
      const code = params.get('careerfolio_code');
      if (code) {
        const exchanged = await firstValueFrom(
          this.http.get<{ success: boolean; user: AuthUser }>(`/v1/auth/exchange?code=${encodeURIComponent(code)}`, {
            withCredentials: true,
          }),
        );
        if (exchanged?.user) {
          this.user.set(exchanged.user);
          this.authenticated.set(true);
        }
        params.delete('careerfolio_code');
        params.delete('ngsw-bypass');
        const next = `${window.location.pathname}${params.toString() ? `?${params}` : ''}`;
        window.history.replaceState({}, '', next === '' ? '/' : next);
      } else {
        const me = await firstValueFrom(
          this.http.get<AuthUser>('/v1/auth/validate', { withCredentials: true }),
        );
        this.user.set(me);
        this.authenticated.set(true);
      }
      if (this.authenticated()) {
        await this.prefs.hydrate();
        this.prefs.start();
        if (code) {
          queueMicrotask(() => {
            void this.router.navigateByUrl('/');
          });
        }
      }
    } catch {
      this.user.set(null);
      this.authenticated.set(false);
    } finally {
      this.ready.set(true);
    }
  }

  loginWithOAuth(provider: 'google' | 'microsoft'): void {
    const origin = encodeURIComponent(window.location.origin);
    window.location.href = `/oauth2/authorization/${provider}?client_origin=${origin}&ngsw-bypass=1`;
  }

  async refresh(): Promise<boolean> {
    if (!environment.authEnabled) {
      return true;
    }
    try {
      const res = await firstValueFrom(
        this.http.post<{ success: boolean; user: AuthUser }>('/v1/auth/refresh', {}, { withCredentials: true }),
      );
      if (res?.user) {
        this.user.set(res.user);
        this.authenticated.set(true);
        return true;
      }
    } catch {
      /* fall through */
    }
    this.authenticated.set(false);
    this.user.set(null);
    return false;
  }

  async logout(): Promise<void> {
    await this.prefs.stop();
    try {
      await firstValueFrom(this.http.post('/v1/auth/logout', {}, { withCredentials: true }));
    } catch {
      /* still leave the session locally */
    }
    this.user.set(null);
    this.authenticated.set(false);
    this.prefs.clearLocal();
    await this.router.navigateByUrl('/login');
  }
}
