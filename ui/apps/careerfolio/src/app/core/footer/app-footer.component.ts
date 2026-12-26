import { Component, inject } from '@angular/core';
import { ShellContextService } from '../shell/shell-context.service';

@Component({
  selector: 'careerfolio-app-footer',
  template: `
    <footer class="app-footer">
      <div class="footer-content">
        <div class="footer-left">
          <div class="footer-strip-item">
            <span class="strip-label">Destination:</span>
            <span class="strip-value">{{ shell.destination() }}</span>
          </div>
          @if (shell.persona(); as persona) {
            <div class="footer-separator"></div>
            <div class="footer-strip-item">
              <span class="strip-label">Persona:</span>
              <span class="strip-value persona">{{ persona }}</span>
            </div>
          }
          <div class="footer-separator"></div>
          <div class="footer-strip-item">
            <span class="strip-label">Status:</span>
            <span class="strip-value">{{ shell.status() }}</span>
          </div>
        </div>
        <div class="footer-right">
          <p class="copy">© {{ year }} CareerFolio</p>
        </div>
      </div>
    </footer>
  `,
  styles: `
    :host { display: block; flex-shrink: 0; z-index: 1000; }
    .app-footer {
      height: var(--mt-shell-footer-height, 3rem); padding: 0 1rem;
      border-top: 1px solid var(--surface-border); background-color: var(--mt-surface-card, var(--surface-card));
      display: flex; align-items: center; box-sizing: border-box;
    }
    .footer-content { display: flex; justify-content: space-between; align-items: center; width: 100%; font-size: 0.75rem; gap: 0.75rem; }
    .footer-left, .footer-right { display: flex; align-items: center; gap: 0.75rem; }
    .footer-separator { width: 1px; height: 24px; background: var(--text-color-secondary); opacity: 0.3; }
    .footer-strip-item { display: flex; align-items: baseline; gap: 0.3rem; white-space: nowrap; }
    .strip-label { font-weight: 500; color: var(--text-color-secondary); }
    .strip-value { font-weight: 600; }
    .persona { text-transform: capitalize; }
    .copy { margin: 0; color: var(--text-color-secondary); }
  `,
})
export class AppFooterComponent {
  readonly shell = inject(ShellContextService);
  readonly year = new Date().getFullYear();
}
