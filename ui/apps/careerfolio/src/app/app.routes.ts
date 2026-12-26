import { Routes } from '@angular/router';
import { HomeComponent } from './home/home.component';
import { OnboardingComponent } from './onboarding/onboarding.component';
import { ProfilePageComponent } from './profile/profile-page.component';
import { JobsPageComponent } from './jobs/jobs-page.component';
import { ResumesPageComponent } from './resumes/resumes-page.component';
import { ApplicationsPageComponent } from './applications/applications-page.component';
import { SettingsPageComponent } from './settings/settings-page.component';
import { LoginComponent } from './login/login.component';
import { authGuard, guestGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [guestGuard] },
  { path: 'signup', component: LoginComponent, canActivate: [guestGuard] },
  { path: '', component: HomeComponent, canActivate: [authGuard] },
  { path: 'onboarding', component: OnboardingComponent, canActivate: [authGuard] },
  { path: 'profile', component: ProfilePageComponent, canActivate: [authGuard] },
  { path: 'jobs', component: JobsPageComponent, canActivate: [authGuard] },
  { path: 'jobs/:id', component: JobsPageComponent, canActivate: [authGuard] },
  { path: 'resumes', component: ResumesPageComponent, canActivate: [authGuard] },
  { path: 'resumes/:id', component: ResumesPageComponent, canActivate: [authGuard] },
  { path: 'applications', component: ApplicationsPageComponent, canActivate: [authGuard] },
  { path: 'applications/:id', component: ApplicationsPageComponent, canActivate: [authGuard] },
  { path: 'settings', component: SettingsPageComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
