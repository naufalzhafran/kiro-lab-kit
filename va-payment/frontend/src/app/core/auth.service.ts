import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginResponse } from './models';

const KEY = 'labbank.session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly session = signal<LoginResponse | null>(this.restore());
  readonly loggedIn = computed(() => this.session() !== null);
  readonly isAdmin = computed(() => this.session()?.role === 'ADMIN');

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, { username, password })
      .pipe(
        tap((s) => {
          localStorage.setItem(KEY, JSON.stringify(s));
          this.session.set(s);
        }),
      );
  }

  logout(): void {
    localStorage.removeItem(KEY);
    this.session.set(null);
  }

  token(): string | null {
    return this.session()?.token ?? null;
  }

  private restore(): LoginResponse | null {
    const raw = localStorage.getItem(KEY);
    return raw ? (JSON.parse(raw) as LoginResponse) : null;
  }
}
