import { ApplicationConfig, inject, isDevMode, provideAppInitializer, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withFetch, withInterceptors } from '@angular/common/http';
import { provideServiceWorker } from '@angular/service-worker';
import { provideCareerFolioUi } from '@careerfolio/ui';
import { provideCareerFolioApiClient } from '@careerfolio/api-client';
import { environment } from '../environments/environment';
import { routes } from './app.routes';
import { ThemeService } from './core/theme/theme.service';
import { provideAppUpdateBootstrap } from './core/pwa/app-update.bootstrap';
import { authInterceptor } from './core/auth/auth.interceptor';
import { AuthService } from './core/auth/auth.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection(),
    provideRouter(routes),
    provideHttpClient(withFetch(), withInterceptors([authInterceptor])),
    provideCareerFolioUi({ darkModeSelector: '.app-dark', defaultAccent: 'emerald' }),
    provideCareerFolioApiClient({ baseUrl: environment.apiBase }),
    provideAppInitializer(() => {
      inject(ThemeService);
    }),
    provideAppInitializer(() => inject(AuthService).bootstrap()),
    provideAppUpdateBootstrap(),
    provideServiceWorker('ngsw-worker.js', {
      enabled: environment.production && !isDevMode(),
      registrationStrategy: 'registerImmediately',
    }),
  ],
};
