import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = async () => {
  if (!environment.authEnabled) {
    return true;
  }
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.ready()) {
    await auth.bootstrap();
  }
  if (auth.authenticated()) {
    return true;
  }
  return router.createUrlTree(['/login']);
};

export const guestGuard: CanActivateFn = async () => {
  if (!environment.authEnabled) {
    return true;
  }
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.ready()) {
    await auth.bootstrap();
  }
  if (auth.authenticated()) {
    return router.createUrlTree(['/']);
  }
  return true;
};
