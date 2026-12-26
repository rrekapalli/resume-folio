import { ChangeDetectorRef, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CareerFolioApi } from '@careerfolio/api-client';
import { AuthService } from '../core/auth/auth.service';
import { ShellContextService } from '../core/shell/shell-context.service';
import { environment } from '../../environments/environment';

@Component({
  selector: 'careerfolio-settings-page',
  imports: [FormsModule],
  template: `
    <div class="page-container">
      <div class="scroll">
        <h1>Settings and privacy</h1>
        <h2>AI</h2>
        <label><input type="checkbox" [(ngModel)]="consentAi" /> Allow model calls for extraction and generation</label>
        <label>Provider <input [(ngModel)]="provider" /></label>
        <label>Model <input [(ngModel)]="model" /></label>
        <button type="button" (click)="saveAi()">Save AI settings</button>
        <h2>Resume import</h2>
        <input type="file" (change)="importResume($event)" />
        @if (importPreview(); as preview) {
          <p>Review proposed rows before they become confirmed.</p>
          <pre>{{ preview }}</pre>
          <button type="button" (click)="confirmImport()">Confirm imported rows</button>
        }
        <h2>Account</h2>
        <button type="button" (click)="exportAccount()">Export my data</button>
        <button type="button" (click)="deleteAccount()">Delete account</button>
        @if (environment.authEnabled) {
          <button type="button" (click)="auth.logout()">Sign out</button>
        }
        <h2>Extensions</h2>
        <button type="button" (click)="pair()">Create pairing code</button>
        @if (pairCode()) { <p>Pairing code: {{ pairCode() }}</p> }
        @for (item of installs(); track item.id) {
          <p>{{ item.label }} · {{ item.revoked ? 'revoked' : 'active' }}
            <button type="button" (click)="revoke(item.id)">Revoke</button>
          </p>
        }
      </div>
    </div>
  `,
  styles: `.scroll { overflow: auto; padding: 1.25rem; } label { display: block; margin: 0.5rem 0; }`,
})
export class SettingsPageComponent implements OnInit {
  readonly api = inject(CareerFolioApi);
  readonly auth = inject(AuthService);
  private readonly shell = inject(ShellContextService);
  private readonly cdr = inject(ChangeDetectorRef);
  readonly environment = environment;
  readonly pairCode = signal('');
  readonly installs = signal<any[]>([]);
  readonly importPreview = signal<any>(null);
  consentAi = false;
  provider = 'ollama';
  model = 'llama3.1:8b';
  importJobId = '';

  ngOnInit(): void {
    this.shell.setDestination('settings');
    this.api.get<any>('/ai/settings').subscribe((s) => {
      this.consentAi = !!s.consentAi;
      this.provider = s.provider || 'ollama';
      this.model = s.model || 'llama3.1:8b';
      this.cdr.detectChanges();
    });
    this.api.get<any[]>('/extension/installations').subscribe((rows) => this.installs.set(rows));
  }

  saveAi(): void {
    this.api.put('/ai/settings', { consentAi: this.consentAi, provider: this.provider, model: this.model }).subscribe();
  }

  exportAccount(): void {
    this.api.get('/me/export').subscribe((data) => {
      const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'careerfolio-export.json';
      a.click();
    });
  }

  deleteAccount(): void {
    this.api.delete('/me').subscribe(() => this.auth.logout());
  }

  pair(): void {
    this.api.post<any>('/extension/pairing', {}).subscribe((r) => this.pairCode.set(r.code));
  }

  revoke(id: string): void {
    this.api.delete(`/extension/installations/${id}`).subscribe(() => {
      this.api.get<any[]>('/extension/installations').subscribe((rows) => this.installs.set(rows));
    });
  }

  importResume(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    this.api.upload<any>('/profile/import', file).subscribe((preview) => {
      this.importPreview.set(preview);
      this.importJobId = preview.jobId;
    });
  }

  confirmImport(): void {
    const preview = this.importPreview();
    this.api.post(`/profile/import/${this.importJobId}/confirm`, { records: preview.records || [] }).subscribe(() => this.importPreview.set(null));
  }
}
