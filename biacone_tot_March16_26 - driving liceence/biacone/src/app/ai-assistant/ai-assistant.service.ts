import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { timeout } from 'rxjs/operators';
import { environment } from '../../environments/environment';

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
  private readonly chatUrl = environment.aiApiUrl + 'chat';

  constructor(private httpClient: HttpClient) {}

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
      .post<AiChatResponse>(this.chatUrl, payload)
      .pipe(timeout(this.REQUEST_TIMEOUT_MS));
  }
}
