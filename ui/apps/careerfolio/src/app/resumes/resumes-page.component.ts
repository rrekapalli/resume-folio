import { ChangeDetectorRef, Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CareerFolioApi } from '@careerfolio/api-client';
import { ShellContextService } from '../core/shell/shell-context.service';

@Component({
  selector: 'careerfolio-resumes-page',
  imports: [FormsModule],
  template: `
    <div class="page">
      <div class="workspace">
        <aside class="drawer list">
          <h2>Resumes</h2>
          <button type="button" class="primary" (click)="create()">New resume</button>
          @for (repo of repos(); track repo.id) {
            <button type="button" [class.active]="current()?.id === repo.id" (click)="open(repo.id)">{{ repo.name }}</button>
          }
          @if (current(); as repo) {
            <h2>Branches</h2>
            @for (branch of repo.branches || []; track branch.id) {
              <button type="button" (click)="branchName = branch.name">{{ branch.name }}</button>
            }
            <h2>History</h2>
            @for (commit of repo.history?.commits || []; track commit.id) {
              <button type="button" (click)="viewCommit(commit.id)">{{ commit.message }}</button>
            }
          }
        </aside>
        <section class="center">
          @if (!current()) {
            <div class="empty">
              <h1>Resume studio</h1>
              <p>Compose from the master profile. Each save is an immutable commit. A draft is not a version.</p>
            </div>
          } @else {
            <div class="row">
              <button type="button" [class.primary]="tab() === 'edit'" (click)="tab.set('edit')">Working tree</button>
              <button type="button" [class.primary]="tab() === 'history'" (click)="tab.set('history')">History</button>
              <button type="button" [class.primary]="tab() === 'compare'" (click)="tab.set('compare')">Compare</button>
              <button type="button" [class.primary]="tab() === 'preview'" (click)="preview()">Preview</button>
            </div>
            @if (historical()) {
              <p class="muted">Historical commit {{ historical().id }} is read-only. Branch from it or restore as a new commit.</p>
            }
            @if (tab() === 'edit') {
              <label>Template
                <select [(ngModel)]="templateId">
                  @for (tpl of templates(); track tpl.id) {
                    <option [value]="tpl.id">{{ tpl.name }}</option>
                  }
                </select>
              </label>
              <label>Type
                <select [(ngModel)]="resumeType">
                  <option value="chronological">Chronological</option>
                  <option value="functional">Functional</option>
                  <option value="hybrid">Hybrid</option>
                  <option value="graduate">Graduate</option>
                  <option value="technical">Technical</option>
                  <option value="executive">Executive</option>
                </select>
              </label>
              <label>Commit message <input [(ngModel)]="message" /></label>
              <label>Working tree JSON
                <textarea [(ngModel)]="draftJson" [readonly]="!!historical()"></textarea>
              </label>
              <div class="row">
                <button type="button" (click)="saveDraft()" [disabled]="!!historical()">Save draft</button>
                <button type="button" class="primary" (click)="commit()" [disabled]="!!historical()">Commit</button>
                <button type="button" (click)="newBranch()">New branch from this commit</button>
                <button type="button" (click)="restore()" [disabled]="!historical()">Restore as new commit</button>
                <button type="button" (click)="merge()">Merge branch</button>
              </div>
            }
            @if (tab() === 'preview') {
              <div class="preview">{{ previewText() }}</div>
            }
            @if (tab() === 'compare') {
              <label>Left commit <input [(ngModel)]="leftId" /></label>
              <label>Right commit <input [(ngModel)]="rightId" /></label>
              <button type="button" (click)="compare()">Compare</button>
              <pre>{{ compareText() }}</pre>
            }
            @if (tab() === 'history') {
              @for (commit of current().history?.commits || []; track commit.id) {
                <p>{{ commit.createdAt }} · {{ commit.branchName }} · {{ commit.message }}</p>
              }
            }
          }
        </section>
        <aside class="right">
          <h2>Export</h2>
          <p class="muted">Export always uses a commit, never a draft.</p>
          <button type="button" (click)="download('pdf')">PDF</button>
          <button type="button" (click)="download('docx')">DOCX</button>
          @if (claims().length) {
            <h2>Claims</h2>
            @for (claim of claims(); track claim.text) {
              <p>{{ claim.status }}: {{ claim.text }}</p>
            }
          }
        </aside>
      </div>
      <div class="bottom">Export jobs: {{ exportStatus() }}</div>
    </div>
  `,
  styleUrl: '../shared/page.scss',
})
export class ResumesPageComponent implements OnInit {
  private readonly api = inject(CareerFolioApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly shell = inject(ShellContextService);
  private readonly cdr = inject(ChangeDetectorRef);
  readonly repos = signal<any[]>([]);
  readonly current = signal<any>(null);
  readonly templates = signal<any[]>([]);
  readonly historical = signal<any>(null);
  readonly tab = signal<'edit' | 'history' | 'compare' | 'preview'>('edit');
  readonly previewText = signal('');
  readonly compareText = signal('');
  readonly claims = signal<any[]>([]);
  readonly exportStatus = signal('Idle');
  templateId = 'tpl_ats';
  resumeType = 'chronological';
  message = 'Save resume';
  draftJson = '';
  branchName = 'main';
  leftId = '';
  rightId = '';
  newBranchName = 'experiment';

  ngOnInit(): void {
    this.shell.setDestination('resumes');
    this.api.get<any[]>('/resume-templates').subscribe((rows) => this.templates.set(rows));
    this.reload();
    const id = this.route.snapshot.paramMap.get('id');
    if (id) this.open(id);
  }

  reload(): void {
    this.api.get<any[]>('/resumes').subscribe((rows) => this.repos.set(rows));
  }

  create(): void {
    this.api.post<any>('/resumes', { name: 'Untitled resume', templateId: 'tpl_ats' }).subscribe((repo) => {
      this.reload();
      void this.router.navigate(['/resumes', repo.id]);
      this.apply(repo);
    });
  }

  open(id: string): void {
    this.api.get<any>(`/resumes/${id}`).subscribe((repo) => this.apply(repo));
  }

  apply(repo: any): void {
    this.current.set(repo);
    this.historical.set(null);
    this.templateId = repo.draft?.templateId || 'tpl_ats';
    this.resumeType = repo.draft?.resumeType || 'chronological';
    this.draftJson = JSON.stringify(repo.draft?.content || {}, null, 2);
    this.branchName = repo.draft?.branchName || 'main';
    this.cdr.detectChanges();
  }

  viewCommit(commitId: string): void {
    this.api.get<any>(`/resumes/${this.current().id}/commits/${commitId}`).subscribe((commit) => {
      this.historical.set(commit);
      this.draftJson = JSON.stringify(commit.content || {}, null, 2);
      this.leftId = commit.parentCommitId || commit.id;
      this.rightId = commit.id;
      this.cdr.detectChanges();
    });
  }

  saveDraft(): void {
    this.api.put(`/resumes/${this.current().id}`, {
      content: JSON.parse(this.draftJson),
      templateId: this.templateId,
      resumeType: this.resumeType,
      branchName: this.branchName,
    }).subscribe(() => this.open(this.current().id));
  }

  commit(): void {
    this.api.post(`/resumes/${this.current().id}/commits`, {
      content: JSON.parse(this.draftJson),
      templateId: this.templateId,
      resumeType: this.resumeType,
      branchName: this.branchName,
      message: this.message,
    }).subscribe(() => this.open(this.current().id));
  }

  newBranch(): void {
    const from = this.historical()?.id || this.current()?.history?.commits?.[0]?.id;
    this.api.post(`/resumes/${this.current().id}/branches`, { name: this.newBranchName, fromCommitId: from }).subscribe(() => this.open(this.current().id));
  }

  restore(): void {
    this.api.post(`/resumes/${this.current().id}/restore`, { commitId: this.historical().id, branchName: this.branchName }).subscribe(() => this.open(this.current().id));
  }

  merge(): void {
    this.api.post(`/resumes/${this.current().id}/merge`, { sourceBranch: this.branchName, targetBranch: 'main', take: 'source' }).subscribe(() => this.open(this.current().id));
  }

  preview(): void {
    this.tab.set('preview');
    const commitId = this.historical()?.id || this.current()?.history?.commits?.[0]?.id;
    const q = commitId ? `?commitId=${commitId}` : '';
    this.api.get<any>(`/resumes/${this.current().id}/preview${q}`).subscribe((p) => this.previewText.set((p.lines || []).join('\n')));
  }

  compare(): void {
    this.api.post<any>(`/resumes/${this.current().id}/compare`, { leftCommitId: this.leftId, rightCommitId: this.rightId }).subscribe((c) => {
      this.compareText.set((c.leftLines || []).join('\n') + '\n---\n' + (c.rightLines || []).join('\n'));
    });
  }

  download(format: string): void {
    const commitId = this.historical()?.id || this.current()?.history?.commits?.[0]?.id;
    if (!commitId) {
      this.exportStatus.set('Commit the working tree before export.');
      return;
    }
    this.api.post<any>(`/resumes/${this.current().id}/validate`, { commitId }).subscribe((v) => {
      this.claims.set(v.claims || []);
      if (v.unsupported) {
        this.exportStatus.set('Unsupported claims block export.');
        return;
      }
      this.exportStatus.set('Ready');
      window.open(`/v1/resumes/${this.current().id}/download?commitId=${commitId}&format=${format}`, '_blank');
    });
  }
}
