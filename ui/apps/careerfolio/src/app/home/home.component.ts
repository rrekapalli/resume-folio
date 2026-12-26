import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { CareerFolioApi } from '@careerfolio/api-client';
import { ShellContextService } from '../core/shell/shell-context.service';

@Component({
  selector: 'careerfolio-home',
  imports: [RouterLink],
  template: `
    <div class="page-container">
      <div class="scroll">
        <p class="kicker">Home</p>
        <h1>Continue or start</h1>
        @if (error()) { <p class="err">{{ error() }}</p> }
        @if (home(); as data) {
          <p>Profile completeness: {{ data.completeness?.percent ?? 0 }}%</p>
          @if (data.completeness?.missing?.length) {
            <p class="muted">Missing: {{ data.completeness.missing.join(', ') }}</p>
          }
          <div class="actions">
            <a routerLink="/profile">Open profile</a>
            <a routerLink="/jobs">Paste a job</a>
            <a routerLink="/resumes">Open resume studio</a>
            <a routerLink="/applications">Applications</a>
          </div>
          <h2>Recent jobs</h2>
          @if (!data.jobs?.length) { <p class="muted">No jobs yet. Paste a description.</p> }
          @for (job of data.jobs; track job.id) {
            <p><a [routerLink]="['/jobs', job.id]">{{ job.title }} · {{ job.company }}</a></p>
          }
          <h2>Resumes</h2>
          @if (!data.resumes?.length) { <p class="muted">No resumes yet. Compose one from the profile.</p> }
          @for (resume of data.resumes; track resume.id) {
            <p><a [routerLink]="['/resumes', resume.id]">{{ resume.name }}</a></p>
          }
          <h2>Pipeline</h2>
          @if (!data.applications?.length) { <p class="muted">No applications recorded.</p> }
          @for (app of data.applications; track app.id) {
            <p><a [routerLink]="['/applications', app.id]">{{ app.jobTitle || 'Application' }} · {{ app.status }}</a></p>
          }
        }
      </div>
    </div>
  `,
  styles: `
    .scroll { overflow: auto; padding: 1.25rem; }
    .kicker { text-transform: uppercase; letter-spacing: 0.08em; font-size: 0.75rem; color: var(--mt-text-muted); }
    .actions { display: flex; gap: 1rem; margin: 1rem 0; }
    .err { color: #b91c1c; }
  `,
})
export class HomeComponent implements OnInit {
  private readonly api = inject(CareerFolioApi);
  private readonly router = inject(Router);
  private readonly shell = inject(ShellContextService);
  readonly home = signal<any>(null);
  readonly error = signal('');

  ngOnInit(): void {
    this.shell.setDestination('home');
    this.api.get<any>('/me').subscribe({
      next: (me) => {
        this.shell.persona.set(me.persona);
        if (!me.onboardingComplete) {
          void this.router.navigateByUrl('/onboarding');
          return;
        }
        this.api.get<any>('/home').subscribe({
          next: (data) => this.home.set(data),
          error: () => this.error.set('Could not load home.'),
        });
      },
      error: () => this.error.set('Could not load account.'),
    });
  }
}
