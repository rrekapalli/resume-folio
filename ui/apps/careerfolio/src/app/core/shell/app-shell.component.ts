import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AppHeaderComponent } from '../header/app-header.component';
import { AppFooterComponent } from '../footer/app-footer.component';
import { AppLeftNavComponent } from '../nav/app-left-nav.component';
import { ShellContextService } from './shell-context.service';

@Component({
  selector: 'careerfolio-app-shell',
  imports: [RouterOutlet, AppHeaderComponent, AppFooterComponent, AppLeftNavComponent],
  template: `
    <div class="app-shell-single">
      <careerfolio-app-header />
      <div class="content-container">
        <careerfolio-app-left-nav />
        <main class="main-content" id="main-content">
          <div class="content-area-wrapper">
            <router-outlet />
          </div>
        </main>
      </div>
      <careerfolio-app-footer />
    </div>
  `,
  styles: `
    :host { display: flex; flex-direction: column; flex: 1 1 auto; min-height: 0; height: 100%; width: 100%; }
    .app-shell-single { display: flex; flex-direction: column; flex: 1 1 auto; min-height: 0; height: 100%; overflow: hidden; width: 100%; }
    .content-container { position: relative; display: flex; flex: 1 1 0; min-height: 0; overflow: hidden; background-color: var(--surface-ground, var(--mt-surface-ground)); }
    .main-content { flex: 1 1 0; min-height: 0; overflow: hidden; display: flex; flex-direction: column; margin-left: 48px; }
    .content-area-wrapper { flex: 1 1 0; min-height: 0; min-width: 0; display: flex; flex-direction: column; overflow: hidden; width: 100%; }
  `,
})
export class AppShellComponent {
  readonly shell = inject(ShellContextService);
}
