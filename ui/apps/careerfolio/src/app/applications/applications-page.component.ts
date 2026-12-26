import { ChangeDetectorRef, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { CareerFolioApi } from '@careerfolio/api-client';
import { ShellContextService } from '../core/shell/shell-context.service';

@Component({
  selector: 'careerfolio-applications-page',
  imports: [FormsModule],
  template: `
    <div class="page">
      <div class="workspace">
        <aside class="drawer list">
          <h2>Applications</h2>
          @for (app of apps(); track app.id) {
            <button type="button" [class.active]="selected()?.id === app.id" (click)="open(app.id)">{{ app.jobTitle || app.id }} · {{ app.status }}</button>
          }
        </aside>
        <section class="center">
          <h1>Record an application</h1>
          <p class="muted">Export or form-fill never marks a job as applied. Record the real outcome after you submit.</p>
          <label>Job
            <select [(ngModel)]="jobId">
              <option value="">Select job</option>
              @for (job of jobs(); track job.id) { <option [value]="job.id">{{ job.title }}</option> }
            </select>
          </label>
          <label>Resume commit id <input [(ngModel)]="commitId" /></label>
          <button type="button" class="primary" (click)="create()">Save application</button>
          @if (selected(); as app) {
            <h2>{{ app.jobTitle }} · {{ app.status }}</h2>
            <p>Bound commit: {{ app.resumeCommitId }}</p>
            <label>Status
              <select [(ngModel)]="status">
                <option>SAVED</option><option>PREPARING</option><option>APPLIED</option>
                <option>INTERVIEW</option><option>OFFER</option><option>REJECTED</option><option>WITHDRAWN</option>
              </select>
            </label>
            <label>Notes <textarea [(ngModel)]="notes"></textarea></label>
            <button type="button" (click)="save()">Update</button>
            <h2>Activity</h2>
            @for (item of app.activities || []; track item.id) {
              <p>{{ item.kind }}: {{ item.body }}</p>
            }
          }
        </section>
        <aside class="right">
          <h2>Pipeline</h2>
          @for (app of apps(); track app.id) {
            <p>{{ app.status }} · {{ app.company }}</p>
          }
        </aside>
      </div>
    </div>
  `,
  styleUrl: '../shared/page.scss',
})
export class ApplicationsPageComponent implements OnInit {
  private readonly api = inject(CareerFolioApi);
  private readonly route = inject(ActivatedRoute);
  private readonly shell = inject(ShellContextService);
  private readonly cdr = inject(ChangeDetectorRef);
  readonly apps = signal<any[]>([]);
  readonly jobs = signal<any[]>([]);
  readonly selected = signal<any>(null);
  jobId = '';
  commitId = '';
  status = 'SAVED';
  notes = '';

  ngOnInit(): void {
    this.shell.setDestination('applications');
    this.reload();
    const id = this.route.snapshot.paramMap.get('id');
    if (id) this.open(id);
  }

  reload(): void {
    this.api.get<any[]>('/applications').subscribe((rows) => this.apps.set(rows));
    this.api.get<any[]>('/jobs').subscribe((rows) => this.jobs.set(rows));
  }

  open(id: string): void {
    this.api.get<any>(`/applications/${id}`).subscribe((app) => {
      this.selected.set(app);
      this.status = app.status;
      this.notes = app.notes || '';
      this.cdr.detectChanges();
    });
  }

  create(): void {
    this.api.post<any>('/applications', { jobOpportunityId: this.jobId, resumeCommitId: this.commitId, status: 'SAVED' }).subscribe((app) => {
      this.reload();
      this.open(app.id);
    });
  }

  save(): void {
    this.api.put(`/applications/${this.selected().id}`, { status: this.status, notes: this.notes }).subscribe(() => this.open(this.selected().id));
  }
}
