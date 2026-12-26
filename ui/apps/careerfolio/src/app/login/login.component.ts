import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../core/auth/auth.service';

@Component({
  selector: 'careerfolio-login',
  imports: [RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly signUp = signal(false);
  readonly isLoading = signal(false);
  readonly errorMessage = signal('');
  readonly year = new Date().getFullYear();

  ngOnInit(): void {
    this.signUp.set(this.route.snapshot.routeConfig?.path === 'signup');
    const error = this.route.snapshot.queryParamMap.get('error');
    if (error === 'unverified_email') {
      this.errorMessage.set('That account does not have a verified email address.');
    } else if (error) {
      this.errorMessage.set('Sign-in failed. Please try again.');
    }
    if (this.auth.authenticated()) {
      void this.router.navigateByUrl('/');
    }
  }

  continueWithGoogle(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');
    this.auth.loginWithOAuth('google');
  }

  continueWithMicrosoft(): void {
    this.isLoading.set(true);
    this.errorMessage.set('');
    this.auth.loginWithOAuth('microsoft');
  }
}
