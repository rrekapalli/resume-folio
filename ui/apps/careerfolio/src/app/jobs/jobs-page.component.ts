import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CareerFolioApi } from '@careerfolio/api-client';
import { ShellContextService } from '../core/shell/shell-context.service';

@Component({
  selector: 'careerfolio-jobs-page',
  imports: [FormsModule],
  template: `
    <div class="page">
      <div class="workspace">
        <aside class="drawer list">
          <h2>Jobs</h2>
          <button type="button" class="primary" (click)="selected.set(null)">Paste a job</button>
          @for (job of jobs(); track job.id) {
            <button type="button" [class.active]="selected()?.id === job.id" (click)="open(job.id)">{{ job.title }}</button>
          }
        </aside>
        <section class="center">
          @if (!selected()) {
            <h1>Capture a job</h1>
            <label>Title <input [(ngModel)]="title" /></label>
            <label>Company <input [(ngModel)]="company" /></label>
            <label>URL (optional) <input [(ngModel)]="sourceUrl" /></label>
            <label>Description <textarea [(ngModel)]="rawText"></textarea></label>
            <div class="row">
              <button type="button" class="primary" (click)="create()">Save job</button>
              <input type="file" (change)="upload($event)" />
            </div>
            @if (error()) { <p>{{ error() }}</p> }
          } @else {
            <h1>{{ selected().title }}</h1>
            <p class="muted">{{ selected().company }} · {{ selected().status }}</p>
            <div class="row">
              <button type="button" (click)="analyze()">Analyze</button>
              <button type="button" (click)="match()">Match</button>
              <button type="button" class="primary" (click)="generate()">Generate resume commit</button>
            </div>
            <h2>Requirements</h2>
            @for (req of selected().requirements || []; track req.id) {
              <p>
                {{ req.requirementType }}: {{ req.text }}
                @if (req.candidateCorrected) { <span class="muted"> · corrected</span> }
                <button type="button" (click)="correct(req, 'preferred')">Mark preferred</button>
                <button type="button" (click)="correct(req, 'required')">Mark required</button>
              </p>
            }
            <h2>Gap questions</h2>
            @for (gap of selected().gapQuestions || []; track gap.id) {
              <label>{{ gap.question }}
                <input [ngModel]="gap.answer" (ngModelChange)="gap.answer = $event" />
              </label>
              <button type="button" (click)="answer(gap)">Save answer</button>
            }
          }
        </section>
        <aside class="right">
          <h2>Match</h2>
          @if (selected()?.match?.fitBand) {
            <p>Fit band: {{ selected().match.fitBand }}</p>
            <p class="muted">{{ selected().match.summary }}</p>
          } @else {
            <p class="muted">Run match after analysis. This is not a hiring probability.</p>
          }
        </aside>
      </div>
    </div>
  `,
  styleUrl: '../shared/page.scss',
})
export class JobsPageComponent implements OnInit {
  private readonly api = inject(CareerFolioApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly shell = inject(ShellContextService);
  readonly jobs = signal<any[]>([]);
  readonly selected = signal<any>(null);
  readonly error = signal('');
  title = '';
  company = '';
  sourceUrl = '';
  rawText = '';

  ngOnInit(): void {
    this.shell.setDestination('jobs');
    this.reload();
    const id = this.route.snapshot.paramMap.get('id');
    if (id) this.open(id);
  }

  reload(): void {
    this.api.get<any[]>('/jobs').subscribe((rows) => this.jobs.set(rows));
  }

  open(id: string): void {
    this.api.get<any>(`/jobs/${id}`).subscribe((job) => this.selected.set(job));
  }

  create(): void {
    this.api.post<any>('/jobs', { title: this.title, company: this.company, sourceUrl: this.sourceUrl, rawText: this.rawText }).subscribe({
      next: (job) => {
        this.reload();
        void this.router.navigate(['/jobs', job.id]);
        this.selected.set(job);
      },
      error: (err) => this.error.set(err?.error?.error || 'Could not save the job. If you used a URL, it may be inaccessible.'),
    });
  }

  upload(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    this.api.upload<any>('/jobs/upload', file).subscribe((job) => {
      this.reload();
      this.selected.set(job);
    });
  }

  analyze(): void {
    this.api.post<any>(`/jobs/${this.selected().id}/analyze`, {}).subscribe((job) => this.selected.set(job));
  }

  match(): void {
    this.api.post<any>(`/jobs/${this.selected().id}/match`, {}).subscribe((job) => this.selected.set(job));
  }

  generate(): void {
    this.api.post<any>(`/jobs/${this.selected().id}/generate-resume`, { templateId: 'tpl_ats' }).subscribe((commit) => {
      void this.router.navigate(['/resumes', commit.repoId]);
    });
  }

  answer(gap: any): void {
    this.api.post<any>(`/jobs/${this.selected().id}/gap-answers`, { id: gap.id, answer: gap.answer }).subscribe((job) => this.selected.set(job));
  }

  correct(req: any, requirementType: string): void {
    this.api.put<any>(`/jobs/${this.selected().id}/requirements/${req.id}`, {
      text: req.text,
      requirementType,
    }).subscribe((job) => this.selected.set(job));
  }
}
