import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MtMenubarComponent, type MtMenubarItem } from '@careerfolio/ui';
import { HeaderThemeMenuComponent } from './header-theme-menu.component';
import { ShellContextService } from '../shell/shell-context.service';
import { AuthService } from '../auth/auth.service';

@Component({
  selector: 'careerfolio-app-header',
  imports: [FormsModule, RouterLink, MtMenubarComponent, HeaderThemeMenuComponent],
  template: `
    <header class="app-header">
      <div class="header-container">
        <div class="header-left">
          <a class="app-title" routerLink="/">CareerFolio</a>
          <mt-menubar [items]="menuItems" ariaLabel="Main navigation" />
          @if (shell.persona(); as persona) {
            <span class="ws-chip"><span class="ws-chip-persona">{{ persona }}</span></span>
          }
        </div>
        <div class="header-right">
          <div class="search-wrap">
            <input
              class="search"
              [ngModel]="shell.searchQuery()"
              (ngModelChange)="shell.searchQuery.set($event)"
              placeholder="Search profile, jobs, resumes"
              aria-label="Search profile, jobs, resumes"
              (keydown.enter)="shell.searchSubmit.next(shell.searchQuery())"
            />
          </div>
          <a class="profile-link" routerLink="/settings">{{ auth.user()?.displayName || 'Account' }}</a>
          <careerfolio-header-theme-menu />
        </div>
      </div>
    </header>
  `,
  styles: `
    :host { display: block; flex-shrink: 0; z-index: 1100; }
    .app-header {
      height: var(--mt-shell-header-height, 3rem);
      border-bottom: 1px solid var(--mt-surface-border, var(--surface-border));
      box-sizing: border-box;
    }
    .header-container {
      display: flex; justify-content: space-between; align-items: center;
      width: 100%; height: 100%; box-sizing: border-box;
      padding: 0 1rem; background-color: var(--mt-surface-card, #fff);
    }
    .header-left { display: flex; align-items: center; gap: 0.75rem; min-width: 0; }
    .app-title { font-size: 1.35rem; font-weight: 700; letter-spacing: -0.02em; color: var(--primary-color); text-decoration: none; }
    .ws-chip {
      display: inline-flex; padding: 0.12rem 0.55rem; border-radius: 1px;
      border: 1px solid var(--mt-surface-border); font-size: var(--mt-fs-sm); text-transform: capitalize;
    }
    .header-right { display: flex; align-items: center; gap: 0.5rem; flex-shrink: 0; }
    .profile-link { color: var(--mt-text); text-decoration: none; font-size: var(--mt-fs-sm); font-weight: 650; }
    .search {
      width: 16.5rem; background: var(--mt-input-bg); border: 1px solid var(--mt-surface-border);
      color: inherit; padding: var(--mt-input-padding); font-size: var(--mt-fs);
      border-radius: 1px; min-height: var(--mt-control-height); box-sizing: border-box;
    }
  `,
})
export class AppHeaderComponent {
  readonly shell = inject(ShellContextService);
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  get menuItems(): MtMenubarItem[] {
    return [
      { label: 'Home', active: this.shell.destination() === 'home', command: () => this.go('/', 'home') },
      { label: 'Profile', active: this.shell.destination() === 'profile', command: () => this.go('/profile', 'profile') },
      { label: 'Jobs', active: this.shell.destination() === 'jobs', command: () => this.go('/jobs', 'jobs') },
      { label: 'Resumes', active: this.shell.destination() === 'resumes', command: () => this.go('/resumes', 'resumes') },
      { label: 'Applications', active: this.shell.destination() === 'applications', command: () => this.go('/applications', 'applications') },
    ];
  }

  private go(path: string, dest: 'home' | 'profile' | 'jobs' | 'resumes' | 'applications'): void {
    this.shell.setDestination(dest);
    void this.router.navigateByUrl(path);
  }
}
