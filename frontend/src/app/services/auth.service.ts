import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginRequest, LoginResponse } from '../models/opd.models';

const STORAGE_KEY = 'opd_session';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/auth`;

  private readonly sessionSubject = new BehaviorSubject<LoginResponse | null>(
    this.readStoredSession()
  );

  readonly currentUser$ = this.sessionSubject.asObservable();

  get currentUser(): LoginResponse | null {
    return this.sessionSubject.value;
  }

  isLoggedIn(): boolean {
    return this.sessionSubject.value !== null && !!this.sessionSubject.value.token;
  }

  getToken(): string | null {
    return this.sessionSubject.value?.token ?? null;
  }

  login(payload: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, payload).pipe(
      tap((session) => {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        this.sessionSubject.next(session);
      })
    );
  }

  logout(): void {
    const token = this.getToken();
    if (token) {
      this.http.post<void>(`${this.baseUrl}/logout`, {}).subscribe({
        error: () => {}
      });
    }
    localStorage.removeItem(STORAGE_KEY);
    this.sessionSubject.next(null);
  }

  private readStoredSession(): LoginResponse | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      return JSON.parse(raw) as LoginResponse;
    } catch {
      return null;
    }
  }
}
