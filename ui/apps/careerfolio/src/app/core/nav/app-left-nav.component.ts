import { Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { MtIconComponent } from '@careerfolio/ui';
import { ShellContextService } from '../shell/shell-context.service';

@Component({
  selector: 'careerfolio-app-left-nav',
  imports: [MtIconComponent],
  template: `
    <nav class="nav-bar left-nav-bar" role="navigation" aria-label="CareerFolio">
      <ul class="nav-menu">
        <li>
          <button type="button" class="nav-icon-btn" [class.active]="shell.destination() === 'home'" title="Home" (click)="go('home', '/')">
            <mt-icon name="home" [size]="14" />
            <span class="btn-label">Home</span>
          </button>
        </li>
        <li>
          <button type="button" class="nav-icon-btn" [class.active]="shell.destination() === 'profile'" title="Profile" (click)="go('profile', '/profile')">
            <mt-icon name="person" [size]="14" />
            <span class="btn-label">Profile</span>
          </button>
        </li>
        <li>
          <button type="button" class="nav-icon-btn" [class.active]="shell.destination() === 'jobs'" title="Jobs" (click)="go('jobs', '/jobs')">
            <mt-icon name="briefcase" [size]="14" />
            <span class="btn-label">Jobs</span>
          </button>
        </li>
        <li>
          <button type="button" class="nav-icon-btn" [class.active]="shell.destination() === 'resumes'" title="Resumes" (click)="go('resumes', '/resumes')">
            <mt-icon name="description" [size]="14" />
            <span class="btn-label">Resumes</span>
          </button>
        </li>
        <li>
          <button type="button" class="nav-icon-btn" [class.active]="shell.destination() === 'applications'" title="Applications" (click)="go('applications', '/applications')">
            <mt-icon name="article" [size]="14" />
            <span class="btn-label">Apps</span>
          </button>
        </li>
      </ul>
      <ul class="nav-menu nav-menu--end">
        <li>
          <button type="button" class="nav-icon-btn" [class.active]="shell.destination() === 'settings'" title="Settings" (click)="go('settings', '/settings')">
            <mt-icon name="settings" [size]="14" />
            <span class="btn-label">Settings</span>
          </button>
        </li>
      </ul>
    </nav>
  `,
  styles: `:host { display: contents; }`,
})
export class AppLeftNavComponent {
  readonly shell = inject(ShellContextService);
  private readonly router = inject(Router);

  go(dest: 'home' | 'profile' | 'jobs' | 'resumes' | 'applications' | 'settings', path: string): void {
    this.shell.setDestination(dest);
    void this.router.navigateByUrl(path);
  }
}
