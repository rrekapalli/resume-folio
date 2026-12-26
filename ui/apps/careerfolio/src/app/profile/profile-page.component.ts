import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CareerFolioApi } from '@careerfolio/api-client';
import { ShellContextService } from '../core/shell/shell-context.service';

const SECTIONS = [
  { id: 'contact', label: 'Contact' },
  { id: 'summaries', label: 'Summaries' },
  { id: 'education', label: 'Education' },
  { id: 'employment', label: 'Employment' },
  { id: 'skills', label: 'Skills' },
  { id: 'projects', label: 'Projects' },
  { id: 'certifications', label: 'Certifications' },
  { id: 'publications', label: 'Publications' },
  { id: 'languages', label: 'Languages' },
  { id: 'awards', label: 'Awards' },
  { id: 'evidence', label: 'Evidence' },
];

@Component({
  selector: 'careerfolio-profile-page',
  imports: [FormsModule],
  template: `
    <div class="page">
      <div class="workspace">
        <aside class="drawer list">
          <h2>Profile</h2>
          @for (section of sections; track section.id) {
            <button type="button" [class.active]="current() === section.id" (click)="current.set(section.id)">{{ section.label }}</button>
          }
        </aside>
        <section class="center">
          @if (current() === 'contact') {
            <h1>Contact</h1>
            <label>Full name <input [(ngModel)]="profile().fullName" /></label>
            <label>Headline <input [(ngModel)]="profile().headline" /></label>
            <label>Email <input [(ngModel)]="profile().email" /></label>
            <label>Phone <input [(ngModel)]="profile().phone" /></label>
            <label>Location <input [(ngModel)]="profile().location" /></label>
            <button type="button" class="primary" (click)="saveContact()">Save contact</button>
          } @else if (current() === 'evidence') {
            <h1>Evidence and documents</h1>
            <input type="file" (change)="upload($event)" />
            <ul>
              @for (doc of documents(); track doc.id) {
                <li>{{ doc.filename }} <button type="button" (click)="removeDoc(doc.id)">Delete</button></li>
              }
            </ul>
            <label>Evidence title <input [(ngModel)]="evidenceTitle" /></label>
            <button type="button" (click)="addEvidence()">Add evidence</button>
            <ul>
              @for (item of evidence(); track item.id) {
                <li>{{ item.title }}</li>
              }
            </ul>
          } @else {
            <h1>{{ current() }}</h1>
            <div class="row">
              <button type="button" class="primary" (click)="startNew()">Add</button>
            </div>
            @for (row of rows(); track row.id) {
              <button type="button" class="row-btn" (click)="edit(row)">{{ label(row) }} · {{ row.provenance }}</button>
            }
            @if (draft()) {
              <label>Primary text <input [(ngModel)]="draftPrimary" /></label>
              <label>Secondary <input [(ngModel)]="draftSecondary" /></label>
              @if (current() === 'employment') {
                <label>Responsibilities (one per line) <textarea [(ngModel)]="responsibilities"></textarea></label>
                <label>Achievements (one per line) <textarea [(ngModel)]="achievements"></textarea></label>
              }
              <label><input type="checkbox" [(ngModel)]="excluded" /> Exclude from generated documents</label>
              <label><input type="checkbox" [(ngModel)]="privateFlag" /> Private</label>
              <div class="row">
                <button type="button" class="primary" (click)="saveRow()">Save</button>
                @if (draftId) {
                  <button type="button" (click)="confirmRow()">Confirm</button>
                  <button type="button" (click)="deleteRow()">Delete</button>
                }
              </div>
            }
          }
        </section>
        <aside class="right">
          <h2>Evidence</h2>
          <p class="muted">Imported or AI-suggested rows cannot support generation until confirmed.</p>
          @if (selected(); as row) {
            <p>Provenance: {{ row.provenance }}</p>
            <p>Excluded: {{ row.excludedFromDocs ? 'yes' : 'no' }}</p>
          }
        </aside>
      </div>
    </div>
  `,
  styleUrl: '../shared/page.scss',
})
export class ProfilePageComponent implements OnInit {
  private readonly api = inject(CareerFolioApi);
  private readonly shell = inject(ShellContextService);
  readonly sections = SECTIONS;
  readonly current = signal('contact');
  readonly documents = signal<any[]>([]);
  readonly evidence = signal<any[]>([]);
  readonly selected = signal<any>(null);
  readonly profile = signal<any>({});
  evidenceTitle = '';
  draftPrimary = '';
  draftSecondary = '';
  responsibilities = '';
  achievements = '';
  excluded = false;
  privateFlag = false;
  draftId = '';
  readonly draft = signal(false);

  ngOnInit(): void {
    this.shell.setDestination('profile');
    this.reload();
  }

  rows(): any[] {
    const key = this.current();
    const rows = this.profile()[key];
    return Array.isArray(rows) ? rows : [];
  }

  reload(): void {
    this.api.get<any>('/profile').subscribe((p) => this.profile.set(p));
    this.api.get<any[]>('/documents').subscribe((d) => this.documents.set(d));
    this.api.get<any[]>('/evidence').subscribe((d) => this.evidence.set(d));
  }

  saveContact(): void {
    this.api.put('/profile', this.profile()).subscribe(() => this.reload());
  }

  startNew(): void {
    this.draft.set(true);
    this.draftId = '';
    this.draftPrimary = '';
    this.draftSecondary = '';
    this.responsibilities = '';
    this.achievements = '';
    this.excluded = false;
    this.privateFlag = false;
  }

  edit(row: any): void {
    this.selected.set(row);
    this.draft.set(true);
    this.draftId = row.id;
    this.draftPrimary = this.label(row);
    this.draftSecondary = row.institution || row.employer || row.body || row.issuer || row.venue || row.proficiency || row.description || '';
    this.responsibilities = (row.responsibilities || []).map((r: any) => r.body).join('\n');
    this.achievements = (row.achievements || []).map((r: any) => r.body).join('\n');
    this.excluded = !!row.excludedFromDocs;
    this.privateFlag = !!row.privateFlag;
  }

  saveRow(): void {
    const body = this.body();
    const req = this.draftId
      ? this.api.put(`/profile/${this.current()}/${this.draftId}`, body)
      : this.api.post(`/profile/${this.current()}`, body);
    req.subscribe(() => {
      this.draft.set(false);
      this.reload();
    });
  }

  confirmRow(): void {
    this.api.post(`/profile/${this.current()}/${this.draftId}/confirm`, {}).subscribe(() => this.reload());
  }

  deleteRow(): void {
    this.api.delete(`/profile/${this.current()}/${this.draftId}`).subscribe(() => {
      this.draft.set(false);
      this.reload();
    });
  }

  upload(event: Event): void {
    const file = (event.target as HTMLInputElement).files?.[0];
    if (!file) return;
    this.api.upload('/documents', file).subscribe(() => this.reload());
  }

  removeDoc(id: string): void {
    this.api.delete(`/documents/${id}`).subscribe(() => this.reload());
  }

  addEvidence(): void {
    this.api.post('/evidence', { title: this.evidenceTitle, kind: 'note' }).subscribe(() => {
      this.evidenceTitle = '';
      this.reload();
    });
  }

  label(row: any): string {
    return row.name || row.title || row.institution || row.employer || row.language || row.label || row.id;
  }

  private body(): any {
    const flags = { excludedFromDocs: this.excluded, privateFlag: this.privateFlag };
    switch (this.current()) {
      case 'summaries': return { title: this.draftPrimary, body: this.draftSecondary, ...flags };
      case 'education': return { qualification: this.draftPrimary, institution: this.draftSecondary, ...flags };
      case 'employment': return {
        title: this.draftPrimary, employer: this.draftSecondary, ...flags,
        responsibilities: this.responsibilities.split('\n').filter(Boolean).map((body) => ({ body })),
        achievements: this.achievements.split('\n').filter(Boolean).map((body) => ({ body })),
      };
      case 'skills': return { name: this.draftPrimary, category: this.draftSecondary || 'technical', ...flags };
      case 'projects': return { name: this.draftPrimary, description: this.draftSecondary, ...flags };
      case 'certifications': return { name: this.draftPrimary, issuer: this.draftSecondary, ...flags };
      case 'publications': return { title: this.draftPrimary, venue: this.draftSecondary, ...flags };
      case 'languages': return { language: this.draftPrimary, proficiency: this.draftSecondary, ...flags };
      case 'awards': return { title: this.draftPrimary, body: this.draftSecondary, ...flags };
      default: return { ...flags };
    }
  }
}
