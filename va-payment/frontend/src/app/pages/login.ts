import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <section class="card narrow">
      <h1>Sign in</h1>
      <p class="muted">Demo users: andi / andi123 · budi / budi123 · admin / admin123</p>
      <form (ngSubmit)="submit()">
        <label>Username <input name="username" [(ngModel)]="username" autocomplete="username" required /></label>
        <label>Password <input name="password" type="password" [(ngModel)]="password" autocomplete="current-password" required /></label>
        @if (error()) {
          <p class="error">{{ error() }}</p>
        }
        <button type="submit">Sign in</button>
      </form>
    </section>
  `,
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  username = '';
  password = '';
  readonly error = signal('');

  submit(): void {
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigateByUrl('/va'),
      error: () => this.error.set('Wrong username or password'),
    });
  }
}
