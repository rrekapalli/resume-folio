import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CareerFolioApi } from '@careerfolio/api-client';
import { ShellContextService } from '../core/shell/shell-context.service';

@Component({
  selector: 'careerfolio-onboarding',
  imports: [FormsModule],
  template: `
    <div class="page-container">
      <div class="card">
        <h1>Choose a persona</h1>
        <p>This lens weights profile completeness. There is no default.</p>
        <label>
          Persona
          <select [(ngModel)]="persona">
            <option value="">Select…</option>
            <option value="graduate">Graduate</option>
            <option value="experienced">Experienced professional</option>
            <option value="executive">Executive</option>
          </select>
        </label>
        @if (error()) { <p class="err">{{ error() }}</p> }
        <button type="button" class="primary" [disabled]="!persona" (click)="save()">Continue</button>
      </div>
    </div>
  `,
  styles: `
    .card { max-width: 28rem; margin: 3rem auto; padding: 1.25rem; background: var(--mt-surface-card); }
    .err { color: #b91c1c; }
    select, button { display: block; margin-top: 0.75rem; }
  `,
})
export class OnboardingComponent {
  private readonly api = inject(CareerFolioApi);
  private readonly router = inject(Router);
  private readonly shell = inject(ShellContextService);
  persona = '';
  readonly error = signal('');

  save(): void {
    if (!this.persona) {
      this.error.set('Choose a persona.');
      return;
    }
    this.api.post<any>('/me/onboarding', { persona: this.persona }).subscribe({
      next: (me) => {
        this.shell.persona.set(me.persona);
        void this.router.navigateByUrl('/');
      },
      error: () => this.error.set('Could not save persona.'),
    });
  }
}
