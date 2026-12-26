import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { filter, map, startWith } from 'rxjs';
import { MtConfirmHostComponent, MtToastHostComponent } from '@careerfolio/ui';
import { AppShellComponent } from './core/shell/app-shell.component';
import { AppUpdateBannerComponent } from './core/pwa/app-update-banner.component';

@Component({
  selector: 'careerfolio-root',
  imports: [RouterOutlet, AppShellComponent, AppUpdateBannerComponent, MtToastHostComponent, MtConfirmHostComponent],
  template: `
    @if (authRoute()) {
      <router-outlet />
    } @else {
      <careerfolio-app-shell />
    }
    <app-update-banner /><mt-toast-host /><mt-confirm-host />
  `,
  styles: `:host { display: flex; flex-direction: column; height: 100%; }`,
})
export class AppComponent {
  private readonly router = inject(Router);
  readonly authRoute = toSignal(
    this.router.events.pipe(
      filter((e): e is NavigationEnd => e instanceof NavigationEnd),
      map(() => this.isAuthPath(this.router.url)),
      startWith(this.isAuthPath(this.router.url)),
    ),
    { initialValue: this.isAuthPath(this.router.url) },
  );

  private isAuthPath(url: string): boolean {
    return url.startsWith('/login') || url.startsWith('/signup');
  }
}
