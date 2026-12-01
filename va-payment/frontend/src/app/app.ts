import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="top">
      <a routerLink="/va" class="brand">Lab Bank <span>VA Payments</span></a>
      <nav>
        @if (auth.loggedIn()) {
          <a routerLink="/va" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }">My VAs</a>
          <a routerLink="/va/new" routerLinkActive="active">New VA</a>
          @if (auth.isAdmin()) {
            <a routerLink="/admin" routerLinkActive="active">Ops search</a>
          }
        }
        <a routerLink="/bank" routerLinkActive="active">Bank simulator</a>
        @if (auth.loggedIn()) {
          <button class="link" (click)="logout()">Sign out {{ auth.session()?.fullName }}</button>
        }
      </nav>
    </header>
    <main><router-outlet /></main>
    <footer class="muted">Training app. All data is dummy.</footer>
  `,
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }
}
