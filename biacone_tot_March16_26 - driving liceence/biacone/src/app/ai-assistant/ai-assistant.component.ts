import { Component, ElementRef, HostListener, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Subscription } from 'rxjs';
import {
  AiAssistantService,
  AiChatMessage,
  AiChatResponse
} from './ai-assistant.service';
import { BIAC_PROMPT_POOL, QuickStartPrompt } from './ai-assistant.prompts';

export interface AiWidgetMessage extends AiChatMessage {
  id?: number;
  failedPrompt?: string;
  displayedContent?: string;
  isStreaming?: boolean;
  isStatus?: boolean;
}

@Component({
  selector: 'app-ai-assistant',
  templateUrl: './ai-assistant.component.html',
  styleUrls: ['./ai-assistant.component.css']
})
export class AiAssistantComponent implements OnInit, OnDestroy {
  @ViewChild('messagesContainer', { static: false })
  messagesContainer: ElementRef;

  @ViewChild('questionTextarea', { static: false })
  questionTextarea: ElementRef;

  isOpen = false;
  isExpanded = false;
  isLoading = false;
  questionInput = '';
  messages: AiWidgetMessage[] = [];
  firstName = 'Admin';
  copiedKey: string | null = null;
  heroLogoFailed = false;
  brandLogoFailed = false;
  confirmClearPending = false;
  showScrollToBottom = false;
  promptBatchKey = 0;
  liveAnnouncement = '';

  readonly loadingStages: string[] = [
    'Understanding your question…',
    'Checking BIACONE operational records…',
    'Verifying unit & shift details…',
    'Preparing your summary…'
  ];
  loadingStageIndex = 0;
  loadingStageText = 'Understanding your question…';

  quickStartPrompts: QuickStartPrompt[] = [];

  private employeeId: number | null = null;
  private conversationEpoch = 0;
  private messageSeq = 0;
  private activeRequestSub: Subscription | null = null;
  private activeQuestionPrompt: string | null = null;
  private copyTimer: any = null;
  private loadingStageTimer: any = null;
  private clearConfirmTimer: any = null;
  private scrollTimer: any = null;
  private scrollRafId: number | null = null;
  private scrollVisibilityTimer: any = null;
  private streamTimerId: number | null = null;
  private activeStreamingMessage: AiWidgetMessage | null = null;

  constructor(private aiAssistantService: AiAssistantService) {}

  get showHeroWelcome(): boolean {
    return this.messages.length === 0 && !this.isLoading;
  }

  ngOnInit(): void {
    this.loadCurrentUser();
    this.refreshQuickStartPrompts(false);
  }

  ngOnDestroy(): void {
    this.cancelActiveRequest(true);
    this.clearCopyTimer();
    this.clearConfirmTimerHandle();
    this.clearScrollHandles();
    this.finishActiveStream();
  }

  @HostListener('document:keydown.escape')
  onEscapeKey(): void {
    if (this.isOpen) {
      this.toggleOpen();
    }
  }

  toggleOpen(): void {
    const opening = !this.isOpen;
    this.isOpen = opening;
    this.loadCurrentUser();
    this.resetConfirmClear();
    if (opening) {
      if (this.showHeroWelcome) {
        this.refreshQuickStartPrompts(true);
      } else {
        this.scrollToBottom(false);
      }
      setTimeout(() => {
        this.autoResizeTextarea();
      }, 0);
    }
  }

  toggleExpand(): void {
    this.isExpanded = !this.isExpanded;
    if (!this.showHeroWelcome) {
      this.scrollToBottom(false);
    }
  }

  onClearButtonClick(): void {
    if (!this.confirmClearPending) {
      this.confirmClearPending = true;
      this.clearConfirmTimerHandle();
      this.clearConfirmTimer = window.setTimeout(() => {
        this.confirmClearPending = false;
        this.clearConfirmTimer = null;
      }, 3000);
      return;
    }
    this.clearChat();
  }

  clearChat(): void {
    this.conversationEpoch += 1;
    this.cancelActiveRequest(true);
    this.resetConfirmClear();
    this.clearScrollHandles();
    this.finishActiveStream();
    this.messages = [];
    this.liveAnnouncement = '';
    this.copiedKey = null;
    this.showScrollToBottom = false;
    this.clearCopyTimer();
    this.loadCurrentUser();
    this.refreshQuickStartPrompts(true);
  }

  trackByPrompt(index: number, item: QuickStartPrompt): string {
    return item && item.id ? item.id : String(index);
  }

  trackByMessage(index: number, item: AiWidgetMessage): number {
    return item && item.id ? item.id : index;
  }

  cancelActiveRequest(silent: boolean = false): void {
    const hadActiveWork = Boolean(this.activeRequestSub) || this.isLoading;
    if (hadActiveWork) {
      this.conversationEpoch += 1;
    }
    this.abortPendingSubscription();
    const stoppedPrompt = this.activeQuestionPrompt;
    this.activeQuestionPrompt = null;
    this.isLoading = false;
    this.stopLoadingStages();

    if (silent || !hadActiveWork) {
      return;
    }

    this.liveAnnouncement = 'Request stopped.';
    if (stoppedPrompt && (!this.questionInput || !this.questionInput.trim())) {
      this.questionInput = stoppedPrompt;
      setTimeout(() => {
        this.autoResizeTextarea();
      }, 0);
    }

    const shouldAlignReply = this.isNearBottom(140);
    this.messages.push({
      id: this.nextMessageId(),
      role: 'assistant',
      content: 'Request stopped. Edit your question below or ask something else.',
      timestamp: new Date(),
      isError: false,
      isStatus: true
    });
    if (shouldAlignReply) {
      this.scrollToBottom(true);
    } else {
      this.scheduleScrollVisibilityRefresh();
    }
  }

  refreshQuickStartPrompts(avoidPrevious: boolean = true): void {
    const previousIds: { [id: string]: boolean } = {};
    if (avoidPrevious) {
      for (let i = 0; i < this.quickStartPrompts.length; i++) {
        previousIds[this.quickStartPrompts[i].id] = true;
      }
    }

    const candidates: QuickStartPrompt[] = [];
    for (let i = 0; i < BIAC_PROMPT_POOL.length; i++) {
      const item = BIAC_PROMPT_POOL[i];
      if (!avoidPrevious || !previousIds[item.id]) {
        candidates.push(item);
      }
    }

    const poolToShuffle = candidates.length >= 4 ? candidates : BIAC_PROMPT_POOL.slice();
    for (let i = poolToShuffle.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      const temp = poolToShuffle[i];
      poolToShuffle[i] = poolToShuffle[j];
      poolToShuffle[j] = temp;
    }

    const picked: QuickStartPrompt[] = [];
    const usedCategories: { [cat: string]: boolean } = {};
    const usedIds: { [id: string]: boolean } = {};

    for (let i = 0; i < poolToShuffle.length && picked.length < 4; i++) {
      const candidate = poolToShuffle[i];
      if (!usedCategories[candidate.category]) {
        usedCategories[candidate.category] = true;
        usedIds[candidate.id] = true;
        picked.push(candidate);
      }
    }

    for (let i = 0; i < poolToShuffle.length && picked.length < 4; i++) {
      const candidate = poolToShuffle[i];
      if (!usedIds[candidate.id]) {
        usedIds[candidate.id] = true;
        picked.push(candidate);
      }
    }

    this.quickStartPrompts = picked;
    this.promptBatchKey += 1;
  }

  sendSuggestedPrompt(prompt: string): void {
    if (this.isLoading) {
      return;
    }
    this.sendQuestion(prompt);
  }

  retryPrompt(prompt: string | undefined): void {
    if (this.isLoading || !prompt) {
      return;
    }
    this.sendQuestion(prompt);
  }

  onMessagesScroll(): void {
    this.updateScrollToBottomVisibility();
  }

  scrollToBottom(smooth: boolean = true): void {
    this.clearScrollHandles();
    this.scrollTimer = window.setTimeout(() => {
      this.scrollTimer = null;
      if (this.messagesContainer && this.messagesContainer.nativeElement) {
        const el: HTMLElement = this.messagesContainer.nativeElement;
        this.applyContainerScroll(el, el.scrollHeight, smooth);
        this.showScrollToBottom = false;
      }
    }, 0);
  }

  copyText(text: string | null | undefined, key: string): void {
    if (!text) {
      return;
    }

    const markCopied = () => {
      this.copiedKey = key;
      this.clearCopyTimer();
      this.copyTimer = window.setTimeout(() => {
        this.copiedKey = null;
        this.copyTimer = null;
      }, 2000);
    };

    try {
      const nav: any = window.navigator;
      if (nav && nav.clipboard && typeof nav.clipboard.writeText === 'function') {
        nav.clipboard.writeText(text).then(
          () => {
            markCopied();
          },
          () => {
            if (this.fallbackCopyText(text)) {
              markCopied();
            }
          }
        );
        return;
      }
    } catch (e) {
      // Fall back to execCommand copy below.
    }

    if (this.fallbackCopyText(text)) {
      markCopied();
    }
  }

  autoResizeTextarea(): void {
    if (!this.questionTextarea || !this.questionTextarea.nativeElement) {
      return;
    }
    const el: HTMLTextAreaElement = this.questionTextarea.nativeElement;
    el.style.height = 'auto';
    const maxHeight = 110;
    const nextHeight = Math.min(el.scrollHeight, maxHeight);
    el.style.height = (nextHeight > 22 ? nextHeight : 22) + 'px';
    el.style.overflowY = el.scrollHeight > maxHeight ? 'auto' : 'hidden';
  }

  onKeyDown(event: KeyboardEvent): void {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendQuestion();
    }
  }

  sendQuestion(prefill?: string): void {
    if (this.isLoading) {
      return;
    }

    const rawText = typeof prefill === 'string' ? prefill : this.questionInput;
    const text = rawText ? rawText.trim() : '';
    if (!text) {
      return;
    }

    this.abortPendingSubscription();
    this.resetConfirmClear();
    this.finishActiveStream();
    this.loadCurrentUser();
    if (this.employeeId === null || this.employeeId <= 0) {
      const shouldAlignReply = this.isNearBottom(140) || this.messages.length === 0;
      this.stopLoadingStages();
      this.messages.push({
        id: this.nextMessageId(),
        role: 'assistant',
        content: 'Session information is missing. Please log out and log back in.',
        timestamp: new Date(),
        isError: true,
        failedPrompt: text
      });
      this.liveAnnouncement = 'Unable to complete request.';
      const replyIndex = this.messages.length - 1;
      if (shouldAlignReply) {
        this.scrollToMessageTop(replyIndex, true);
      } else {
        this.scheduleScrollVisibilityRefresh();
      }
      return;
    }

    const recentHistory = this.buildRequestHistory();

    this.messages.push({
      id: this.nextMessageId(),
      role: 'user',
      content: text,
      timestamp: new Date()
    });

    if (typeof prefill !== 'string') {
      this.questionInput = '';
      this.resetTextareaHeight();
    }

    this.activeQuestionPrompt = text;
    this.isLoading = true;
    this.liveAnnouncement = 'BIACONE AI is analyzing your question.';
    this.startLoadingStages();
    const requestEpoch = this.conversationEpoch;
    this.scrollToBottom(true);

    this.activeRequestSub = this.aiAssistantService
      .askQuestion(this.employeeId, text, recentHistory)
      .subscribe(
        (res: AiChatResponse) => {
          this.activeRequestSub = null;
          this.activeQuestionPrompt = null;
          if (requestEpoch !== this.conversationEpoch) {
            return;
          }
          const shouldAlignReply = this.isNearBottom(140) || this.messages.length <= 1;
          this.isLoading = false;
          this.stopLoadingStages();
          const answerText = res && res.answer ? res.answer : 'No response received from AI Assistant.';
          const assistantMsg: AiWidgetMessage = {
            id: this.nextMessageId(),
            role: 'assistant',
            content: answerText,
            displayedContent: '',
            formattedContent: '',
            timestamp: new Date(),
            isError: false,
            isStreaming: false
          };
          this.messages.push(assistantMsg);
          this.liveAnnouncement = 'Response received.';
          const replyIndex = this.messages.length - 1;
          this.startMessageStream(assistantMsg);
          if (shouldAlignReply) {
            this.scrollToMessageTop(replyIndex, true);
          } else {
            this.scheduleScrollVisibilityRefresh();
          }
        },
        (err: any) => {
          this.activeRequestSub = null;
          this.activeQuestionPrompt = null;
          if (requestEpoch !== this.conversationEpoch) {
            return;
          }
          const shouldAlignReply = this.isNearBottom(140) || this.messages.length <= 1;
          this.isLoading = false;
          this.stopLoadingStages();
          this.messages.push({
            id: this.nextMessageId(),
            role: 'assistant',
            content: this.extractErrorMessage(err),
            timestamp: new Date(),
            isError: true,
            failedPrompt: text
          });
          this.liveAnnouncement = 'Unable to complete request.';
          const replyIndex = this.messages.length - 1;
          if (shouldAlignReply) {
            this.scrollToMessageTop(replyIndex, true);
          } else {
            this.scheduleScrollVisibilityRefresh();
          }
        }
      );
  }

  finishActiveStream(): void {
    if (this.streamTimerId !== null) {
      window.clearInterval(this.streamTimerId);
      this.streamTimerId = null;
    }
    if (this.activeStreamingMessage) {
      const msg = this.activeStreamingMessage;
      this.activeStreamingMessage = null;
      msg.displayedContent = msg.content;
      msg.isStreaming = false;
      msg.formattedContent = this.formatMarkdown(msg.content);
      this.scheduleScrollVisibilityRefresh();
    }
  }

  getRenderedMessageHtml(msg: AiWidgetMessage): string {
    if (!msg) {
      return '';
    }
    if (msg.formattedContent) {
      return msg.formattedContent;
    }
    const rawText = msg.isStreaming
      ? this.balancePartialMarkdown(msg.displayedContent || '')
      : msg.content;
    return this.formatMarkdown(rawText || '');
  }

  formatMarkdown(raw: string): string {
    if (!raw || typeof raw !== 'string') {
      return '';
    }

    const escaped = this.escapeHtml(raw.replace(/\r\n?/g, '\n'));
    const lines = escaped.split('\n');
    const htmlParts: string[] = [];
    let paragraphLines: string[] = [];
    let activeList: 'ul' | 'ol' | null = null;

    const flushParagraph = () => {
      if (paragraphLines.length > 0) {
        htmlParts.push('<p class="biac-ai-md-p">' + paragraphLines.join('<br>') + '</p>');
        paragraphLines = [];
      }
    };

    const closeList = () => {
      if (activeList === 'ul') {
        htmlParts.push('</ul>');
        activeList = null;
      } else if (activeList === 'ol') {
        htmlParts.push('</ol>');
        activeList = null;
      }
    };

    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      const trimmed = line.trim();

      if (!trimmed) {
        flushParagraph();
        closeList();
        continue;
      }

      const headingMatch = line.match(/^\s*#{1,4}\s+(.+)$/);
      if (headingMatch) {
        flushParagraph();
        closeList();
        htmlParts.push(
          '<div class="biac-ai-md-heading">' +
            this.formatInlineMarkdown(headingMatch[1].trim()) +
            '</div>'
        );
        continue;
      }

      const ulMatch = line.match(/^\s*[-*]\s+(.+)$/);
      if (ulMatch) {
        flushParagraph();
        if (activeList === 'ol') {
          closeList();
        }
        if (activeList !== 'ul') {
          htmlParts.push('<ul class="biac-ai-md-list">');
          activeList = 'ul';
        }
        htmlParts.push('<li>' + this.formatInlineMarkdown(ulMatch[1]) + '</li>');
        continue;
      }

      const olMatch = line.match(/^\s*\d+\.\s+(.+)$/);
      if (olMatch) {
        flushParagraph();
        if (activeList === 'ul') {
          closeList();
        }
        if (activeList !== 'ol') {
          htmlParts.push('<ol class="biac-ai-md-list">');
          activeList = 'ol';
        }
        htmlParts.push('<li>' + this.formatInlineMarkdown(olMatch[1]) + '</li>');
        continue;
      }

      closeList();
      paragraphLines.push(this.formatInlineMarkdown(line));
    }

    flushParagraph();
    closeList();

    return htmlParts.join('');
  }

  private startLoadingStages(): void {
    this.stopLoadingStages();
    this.loadingStageIndex = 0;
    this.loadingStageText = this.loadingStages[0];
    this.loadingStageTimer = window.setInterval(() => {
      if (this.loadingStageIndex < this.loadingStages.length - 1) {
        this.loadingStageIndex += 1;
        this.loadingStageText = this.loadingStages[this.loadingStageIndex];
      }
    }, 1800);
  }

  private stopLoadingStages(): void {
    if (this.loadingStageTimer !== null) {
      window.clearInterval(this.loadingStageTimer);
      this.loadingStageTimer = null;
    }
    this.loadingStageIndex = 0;
    this.loadingStageText = this.loadingStages[0];
  }

  private clearCopyTimer(): void {
    if (this.copyTimer !== null) {
      window.clearTimeout(this.copyTimer);
      this.copyTimer = null;
    }
  }

  private clearConfirmTimerHandle(): void {
    if (this.clearConfirmTimer !== null) {
      window.clearTimeout(this.clearConfirmTimer);
      this.clearConfirmTimer = null;
    }
  }

  private resetConfirmClear(): void {
    this.confirmClearPending = false;
    this.clearConfirmTimerHandle();
  }

  private isNearBottom(threshold: number = 140): boolean {
    if (!this.messagesContainer || !this.messagesContainer.nativeElement) {
      return true;
    }
    const el: HTMLElement = this.messagesContainer.nativeElement;
    return el.scrollHeight - el.scrollTop - el.clientHeight <= threshold;
  }

  private updateScrollToBottomVisibility(): void {
    if (!this.messagesContainer || !this.messagesContainer.nativeElement) {
      this.showScrollToBottom = false;
      return;
    }
    const el: HTMLElement = this.messagesContainer.nativeElement;
    const distanceFromBottom = el.scrollHeight - el.scrollTop - el.clientHeight;
    this.showScrollToBottom = distanceFromBottom > 120;
  }

  private scheduleScrollVisibilityRefresh(): void {
    if (this.scrollVisibilityTimer !== null) {
      window.clearTimeout(this.scrollVisibilityTimer);
      this.scrollVisibilityTimer = null;
    }
    this.scrollVisibilityTimer = window.setTimeout(() => {
      this.scrollVisibilityTimer = null;
      this.updateScrollToBottomVisibility();
    }, 0);
  }

  private applyContainerScroll(el: HTMLElement, targetTop: number, smooth: boolean): void {
    if (smooth && typeof el.scrollTo === 'function') {
      try {
        el.scrollTo({ top: targetTop, behavior: 'smooth' });
        return;
      } catch (e) {
        // Fallback below when browser rejects ScrollToOptions.
      }
    }
    el.scrollTop = targetTop;
  }

  private scrollToMessageTop(index: number, smooth: boolean = true): void {
    this.clearScrollHandles();
    this.scrollTimer = window.setTimeout(() => {
      this.scrollTimer = null;
      const runAlign = () => {
        this.scrollRafId = null;
        if (!this.messagesContainer || !this.messagesContainer.nativeElement) {
          return;
        }
        const container: HTMLElement = this.messagesContainer.nativeElement;
        const targetEl = container.querySelector('[data-msg-index="' + index + '"]');
        if (!targetEl) {
          return;
        }
        const containerRect = container.getBoundingClientRect();
        const msgRect = targetEl.getBoundingClientRect();
        const rawTop = container.scrollTop + (msgRect.top - containerRect.top) - 12;
        const maxScroll = Math.max(0, container.scrollHeight - container.clientHeight);
        const targetTop = Math.min(maxScroll, Math.max(0, rawTop));
        this.applyContainerScroll(container, targetTop, smooth);
        this.updateScrollToBottomVisibility();
        this.scrollVisibilityTimer = window.setTimeout(() => {
          this.scrollVisibilityTimer = null;
          this.updateScrollToBottomVisibility();
        }, smooth ? 380 : 0);
      };

      if (typeof window.requestAnimationFrame === 'function') {
        this.scrollRafId = window.requestAnimationFrame(runAlign);
      } else {
        runAlign();
      }
    }, 0);
  }

  private clearScrollHandles(): void {
    if (this.scrollTimer !== null) {
      window.clearTimeout(this.scrollTimer);
      this.scrollTimer = null;
    }
    if (this.scrollRafId !== null && typeof window.cancelAnimationFrame === 'function') {
      window.cancelAnimationFrame(this.scrollRafId);
      this.scrollRafId = null;
    }
    if (this.scrollVisibilityTimer !== null) {
      window.clearTimeout(this.scrollVisibilityTimer);
      this.scrollVisibilityTimer = null;
    }
  }

  private prefersReducedMotion(): boolean {
    try {
      return Boolean(
        window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches
      );
    } catch (e) {
      return false;
    }
  }

  private tokenizeForStream(text: string): string[] {
    if (!text) {
      return [];
    }
    const matches = text.match(/\s*\S+\s*/g);
    return matches ? matches : [text];
  }

  private balancePartialMarkdown(partial: string): string {
    if (!partial || typeof partial !== 'string') {
      return '';
    }
    const lastNewline = partial.lastIndexOf('\n');
    const prefix = lastNewline >= 0 ? partial.slice(0, lastNewline + 1) : '';
    const currentLine = lastNewline >= 0 ? partial.slice(lastNewline + 1) : partial;

    const trailingSpaceMatch = currentLine.match(/(\s*)$/);
    const trailingSpace = trailingSpaceMatch ? trailingSpaceMatch[1] : '';
    let lineBody = trailingSpace
      ? currentLine.slice(0, currentLine.length - trailingSpace.length)
      : currentLine;

    if (!lineBody) {
      return partial;
    }

    const backtickMatches = lineBody.match(/`/g);
    if (backtickMatches && backtickMatches.length % 2 === 1) {
      const lastTick = lineBody.lastIndexOf('`');
      if (lastTick < lineBody.length - 1) {
        lineBody += '`';
      }
    }

    const lineOutsideCode = lineBody.replace(/`[^`]*`/g, '');

    const boldMatches = lineOutsideCode.match(/\*\*/g);
    if (boldMatches && boldMatches.length % 2 === 1) {
      const lastBold = lineBody.lastIndexOf('**');
      if (lastBold >= 0 && lastBold < lineBody.length - 2) {
        lineBody += '**';
      }
    }

    const withoutBulletsAndBold = lineOutsideCode
      .replace(/^\s*\*\s+/, '')
      .replace(/\*\*/g, '');
    const italicMatches = withoutBulletsAndBold.match(/\*/g);
    if (italicMatches && italicMatches.length % 2 === 1) {
      const lastStar = lineBody.lastIndexOf('*');
      if (lastStar >= 0 && lastStar < lineBody.length - 1) {
        lineBody += '*';
      }
    }

    return prefix + lineBody + trailingSpace;
  }

  private startMessageStream(msg: AiWidgetMessage): void {
    this.finishActiveStream();

    const fullText = msg && typeof msg.content === 'string' ? msg.content : '';
    const tokens = this.tokenizeForStream(fullText);

    if (tokens.length <= 2 || this.prefersReducedMotion()) {
      msg.displayedContent = fullText;
      msg.isStreaming = false;
      msg.formattedContent = this.formatMarkdown(fullText);
      this.scheduleScrollVisibilityRefresh();
      return;
    }

    const tokensPerTick = Math.max(1, Math.ceil(tokens.length / 75));
    let cursor = Math.min(tokens.length, tokensPerTick);
    let revealed = tokens.slice(0, cursor).join('');

    msg.displayedContent = revealed;
    msg.isStreaming = cursor < tokens.length;
    msg.formattedContent = msg.isStreaming
      ? this.formatMarkdown(this.balancePartialMarkdown(revealed))
      : this.formatMarkdown(fullText);

    if (!msg.isStreaming) {
      msg.displayedContent = fullText;
      this.scheduleScrollVisibilityRefresh();
      return;
    }

    this.activeStreamingMessage = msg;
    this.streamTimerId = window.setInterval(() => {
      if (!this.activeStreamingMessage) {
        if (this.streamTimerId !== null) {
          window.clearInterval(this.streamTimerId);
          this.streamTimerId = null;
        }
        return;
      }

      const nextEnd = Math.min(tokens.length, cursor + tokensPerTick);
      revealed += tokens.slice(cursor, nextEnd).join('');
      cursor = nextEnd;

      if (cursor >= tokens.length) {
        this.finishActiveStream();
        return;
      }

      msg.displayedContent = revealed;
      msg.formattedContent = this.formatMarkdown(this.balancePartialMarkdown(revealed));
      this.updateScrollToBottomVisibility();
    }, 24);
  }

  private fallbackCopyText(text: string): boolean {
    let textarea: HTMLTextAreaElement | null = null;
    try {
      textarea = document.createElement('textarea');
      textarea.value = text;
      textarea.setAttribute('readonly', '');
      textarea.style.position = 'fixed';
      textarea.style.top = '-9999px';
      textarea.style.left = '-9999px';
      textarea.style.opacity = '0';
      document.body.appendChild(textarea);
      textarea.select();
      textarea.setSelectionRange(0, textarea.value.length);
      return Boolean(document.execCommand('copy'));
    } catch (e) {
      return false;
    } finally {
      if (textarea && textarea.parentNode) {
        textarea.parentNode.removeChild(textarea);
      }
    }
  }

  private resetTextareaHeight(): void {
    setTimeout(() => {
      if (this.questionTextarea && this.questionTextarea.nativeElement) {
        const el: HTMLTextAreaElement = this.questionTextarea.nativeElement;
        el.style.height = 'auto';
        el.style.overflowY = 'hidden';
      }
    }, 0);
  }

  private escapeHtml(text: string): string {
    return text
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  private formatInlineMarkdown(escapedLine: string): string {
    const codeSpans: string[] = [];
    let formatted = escapedLine.replace(/`([^`\n]+)`/g, (match: string, codeBody: string) => {
      const idx = codeSpans.length;
      codeSpans.push('<code class="biac-ai-inline-code">' + codeBody + '</code>');
      return '\u0000BIAC_CODE_' + idx + '\u0000';
    });

    formatted = formatted.replace(/\*\*([^\n]+?)\*\*/g, '<strong>$1</strong>');
    formatted = formatted.replace(/(^|[^*])\*([^\s*](?:[^*\n]*?[^\s*])?)\*(?!\*)/g, '$1<em>$2</em>');

    return formatted.replace(/\u0000BIAC_CODE_(\d+)\u0000/g, (match: string, idx: string) => {
      return codeSpans[Number(idx)];
    });
  }

  private loadCurrentUser(): void {
    try {
      const userStr = sessionStorage.getItem('user');
      if (!userStr) {
        this.employeeId = null;
        this.firstName = 'Admin';
        return;
      }
      const user = JSON.parse(userStr);
      if (user && user.employeeId !== undefined && user.employeeId !== null) {
        const parsedId = Number(user.employeeId);
        this.employeeId =
          isFinite(parsedId) && parsedId > 0 && Math.floor(parsedId) === parsedId
            ? parsedId
            : null;
      } else {
        this.employeeId = null;
      }

      if (user && typeof user.firstName === 'string' && user.firstName.trim().length > 0) {
        this.firstName = user.firstName.trim();
      } else {
        this.firstName = 'Admin';
      }
    } catch (e) {
      this.employeeId = null;
      this.firstName = 'Admin';
    }
  }

  private buildRequestHistory(): Array<{ role: string; content: string }> {
    const cleanHistory: Array<{ role: string; content: string }> = [];
    for (let i = 0; i < this.messages.length; i++) {
      const msg = this.messages[i];
      if (!msg || msg.isError || msg.isStatus) {
        continue;
      }
      if (msg.role !== 'user' && msg.role !== 'assistant') {
        continue;
      }
      const trimmed = typeof msg.content === 'string' ? msg.content.trim() : '';
      if (!trimmed) {
        continue;
      }
      const bounded = trimmed.length > 1000 ? trimmed.slice(0, 997) + '...' : trimmed;
      cleanHistory.push({
        role: msg.role,
        content: bounded
      });
    }
    return cleanHistory.slice(-8);
  }

  private nextMessageId(): number {
    this.messageSeq += 1;
    return this.messageSeq;
  }

  private abortPendingSubscription(): void {
    if (this.activeRequestSub) {
      const sub = this.activeRequestSub;
      this.activeRequestSub = null;
      sub.unsubscribe();
    }
  }

  private extractErrorMessage(err: any): string {
    if ((err && err.name === 'TimeoutError') || (err && err.status === 504)) {
      return 'The request timed out after 60 seconds. Please try a narrower date range or unit filter.';
    }
    if (err && err.status === 403) {
      return 'Access denied: Super Admin privileges are required.';
    }
    if (err && err.status === 0) {
      return 'AI Assistant service is currently offline. Please verify the backend is running.';
    }
    if (err && err.error && err.error.detail) {
      const detail = err.error.detail;
      if (typeof detail === 'string' && detail.trim().length > 0) {
        return detail.trim();
      }
      if (Array.isArray(detail) && detail.length > 0) {
        const msgs: string[] = [];
        for (let i = 0; i < detail.length; i++) {
          const item = detail[i];
          if (item && typeof item.msg === 'string' && item.msg.trim().length > 0) {
            msgs.push(item.msg.trim());
          }
        }
        if (msgs.length > 0) {
          return 'Request validation failed: ' + msgs.join('; ');
        }
        return 'Request validation failed. Please check your question and try again.';
      }
    }
    if (err && err.status === 422) {
      return 'Your message could not be validated. Please shorten or rephrase it and try again.';
    }
    return 'Unable to reach the AI Assistant right now. Please try again.';
  }
}
