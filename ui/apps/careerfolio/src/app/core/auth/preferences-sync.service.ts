import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import { DEFAULT_APPEARANCE, ThemeService } from '../theme/theme.service';

const PREFIX = 'careerfolio.';
const APPEARANCE_KEY = 'careerfolio.appearance.v2';

@Injectable({ providedIn: 'root' })
export class PreferencesSyncService {
  private readonly http = inject(HttpClient);
  private readonly theme = inject(ThemeService);
  private timer: ReturnType<typeof setInterval> | null = null;
  private lastJson = '';

  async hydrate(): Promise<void> {
    if (!environment.authEnabled) {
      return;
    }
    try {
      const remote = await firstValueFrom(
        this.http.get<Record<string, unknown>>('/v1/me/preferences', { withCredentials: true }),
      );
      this.replaceLocal(remote && typeof remote === 'object' ? remote : {});
    } catch {
      /* keep local cache */
    }
  }

  start(): void {
    if (!environment.authEnabled || this.timer) {
      return;
    }
    this.timer = setInterval(() => this.flush(), 4000);
    window.addEventListener('visibilitychange', this.onHide);
  }

  async stop(): Promise<void> {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
    window.removeEventListener('visibilitychange', this.onHide);
    await this.flush();
  }

  clearLocal(): void {
    this.lastJson = '';
    this.removeCareerFolioKeys();
    this.theme.setAppearance(DEFAULT_APPEARANCE);
  }

  rememberWorkspace(workspaceId: string): void {
    try {
      localStorage.setItem('careerfolio.lastWorkspace', workspaceId);
    } catch {
      /* ignore */
    }
  }

  lastWorkspace(): string | null {
    try {
      return localStorage.getItem('careerfolio.lastWorkspace');
    } catch {
      return null;
    }
  }

  private readonly onHide = () => {
    if (document.visibilityState === 'hidden') {
      void this.flush();
    }
  };

  private snapshot(): Record<string, unknown> {
    const out: Record<string, unknown> = {};
    try {
      for (let i = 0; i < localStorage.length; i++) {
        const key = localStorage.key(i);
        if (!key || !key.startsWith(PREFIX)) {
          continue;
        }
        const raw = localStorage.getItem(key);
        if (raw == null) {
          continue;
        }
        try {
          out[key] = JSON.parse(raw);
        } catch {
          out[key] = raw;
        }
      }
    } catch {
      /* private mode */
    }
    return out;
  }

  private replaceLocal(remote: Record<string, unknown>): void {
    this.removeCareerFolioKeys();
    this.apply(remote);
    const appearance = remote[APPEARANCE_KEY] ?? remote['appearance'];
    if (appearance && typeof appearance === 'object') {
      this.theme.setAppearance(appearance as never);
    } else {
      this.theme.setAppearance(DEFAULT_APPEARANCE);
    }
    this.lastJson = JSON.stringify(this.snapshot());
  }

  private apply(remote: Record<string, unknown>): void {
    try {
      for (const [key, value] of Object.entries(remote)) {
        if (!key.startsWith(PREFIX) && key !== 'appearance') {
          continue;
        }
        const storageKey = key === 'appearance' ? APPEARANCE_KEY : key;
        const raw = typeof value === 'string' ? value : JSON.stringify(value);
        localStorage.setItem(storageKey, raw);
      }
    } catch {
      /* ignore */
    }
  }

  private removeCareerFolioKeys(): void {
    try {
      const keys: string[] = [];
      for (let i = 0; i < localStorage.length; i++) {
        const key = localStorage.key(i);
        if (key?.startsWith(PREFIX)) {
          keys.push(key);
        }
      }
      for (const key of keys) {
        localStorage.removeItem(key);
      }
    } catch {
      /* private mode */
    }
  }

  private async flush(): Promise<void> {
    if (!environment.authEnabled) {
      return;
    }
    const body = this.snapshot();
    const json = JSON.stringify(body);
    if (json === this.lastJson) {
      return;
    }
    try {
      await firstValueFrom(this.http.put('/v1/me/preferences', body, { withCredentials: true }));
      this.lastJson = json;
    } catch {
      /* retry on next tick */
    }
  }
}
