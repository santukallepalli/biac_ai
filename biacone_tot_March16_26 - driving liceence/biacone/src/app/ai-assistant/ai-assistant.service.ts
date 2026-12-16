import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of, throwError } from 'rxjs';
import { catchError, map, timeout } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface AiAccessResponse {
  allowed: boolean;
  roleId: number | null;
  roleName: string | null;
  unitId: number | null;
  unitName?: string | null;
  scope: 'all' | 'unit' | null;
  modules: string[];
  reason?: string | null;
}

export interface AiTokenResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface AiChatMessage {
  role: 'user' | 'assistant';
  content: string;
  formattedContent?: string;
  timestamp: Date;
  sql?: string | null;
  rowCount?: number;
  executionMs?: number;
  showSql?: boolean;
  isError?: boolean;
}

export interface AiChatRequest {
  employeeId: number;
  question: string;
  history: Array<{ role: string; content: string }>;
}

export interface AiChatResponse {
  answer: string;
  sql: string | null;
  rowCount: number;
  executionMs: number;
}

@Injectable({
  providedIn: 'root'
})
export class AiAssistantService {
  readonly REQUEST_TIMEOUT_MS = 60000;
  readonly ACCESS_TIMEOUT_MS = 10000;
  readonly TOKEN_TIMEOUT_MS = 8000;
  private readonly TOKEN_STORAGE_KEY = 'biac_ai_token';
  private readonly baseUrl = environment.aiApiUrl.endsWith('/')
    ? environment.aiApiUrl
    : environment.aiApiUrl + '/';
  private readonly tokenUrl = this.baseUrl + 'auth/token';
  private readonly chatUrl = this.baseUrl + 'chat';
  private readonly accessUrl = this.baseUrl + 'access';

  constructor(private httpClient: HttpClient) {}

  getToken(): string | null {
    try {
      const token = sessionStorage.getItem(this.TOKEN_STORAGE_KEY);
      return token && token.trim().length > 0 ? token.trim() : null;
    } catch (e) {
      return null;
    }
  }

  setToken(token: string): void {
    try {
      if (token && token.trim().length > 0) {
        sessionStorage.setItem(this.TOKEN_STORAGE_KEY, token.trim());
      }
    } catch (e) {
      // Ignore storage write failures safely.
    }
  }

  clearToken(): void {
    try {
      sessionStorage.removeItem(this.TOKEN_STORAGE_KEY);
    } catch (e) {
      // Ignore storage removal failures safely.
    }
  }

  issueToken(userName: string, password: string): Observable<string | null> {
    this.clearToken();
    if (!userName || !password) {
      return of(null);
    }
    return this.httpClient
      .post<AiTokenResponse>(this.tokenUrl, {
        userName: userName,
        password: password
      })
      .pipe(
        timeout(this.TOKEN_TIMEOUT_MS),
        map((res: AiTokenResponse) => {
          const token = res && res.accessToken ? String(res.accessToken).trim() : '';
          if (token) {
            this.setToken(token);
            return token;
          }
          return null;
        }),
        catchError(() => of(null))
      );
  }

  checkAccess(employeeId: number): Observable<AiAccessResponse> {
    if (!employeeId || employeeId <= 0) {
      return of(this.createDeniedAccessFallback());
    }
    const url = this.accessUrl + '?employeeId=' + encodeURIComponent(String(employeeId));
    return this.httpClient.get<AiAccessResponse>(url, this.buildAuthOptions()).pipe(
      timeout(this.ACCESS_TIMEOUT_MS),
      catchError((err: any) => {
        if (err && err.status === 401) {
          this.clearToken();
          return of(this.createDeniedAccessFallback('token_expired'));
        }
        return of(this.createDeniedAccessFallback());
      })
    );
  }

  askQuestion(
    employeeId: number,
    question: string,
    history: Array<{ role: string; content: string }>
  ): Observable<AiChatResponse> {
    const payload: AiChatRequest = {
      employeeId: employeeId,
      question: question,
      history: history
    };
    return this.httpClient
      .post<AiChatResponse>(this.chatUrl, payload, this.buildAuthOptions())
      .pipe(
        timeout(this.REQUEST_TIMEOUT_MS),
        catchError((err: any) => {
          if (err && err.status === 401) {
            this.clearToken();
          }
          return throwError(err);
        })
      );
  }

  private buildAuthOptions(): { headers?: HttpHeaders } {
    const token = this.getToken();
    if (!token) {
      return {};
    }
    return {
      headers: new HttpHeaders({
        Authorization: 'Bearer ' + token
      })
    };
  }

  private createDeniedAccessFallback(reason: string | null = null): AiAccessResponse {
    return {
      allowed: false,
      roleId: null,
      roleName: null,
      unitId: null,
      scope: null,
      modules: [],
      reason: reason
    };
  }
}
