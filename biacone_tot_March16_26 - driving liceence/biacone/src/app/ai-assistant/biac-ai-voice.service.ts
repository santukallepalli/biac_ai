import { Injectable, NgZone } from '@angular/core';
import { Subject } from 'rxjs';

export interface VoiceTranscriptEvent {
  text: string;
  isFinal: boolean;
}

export interface VoiceStateSnapshot {
  isListening: boolean;
  speakingKey: string | null;
  errorMessage: string | null;
}

export interface SpeechSummaryResult {
  text: string;
  isSummarized: boolean;
}

interface ParsedSpeechBlock {
  kind: 'heading' | 'prose' | 'omitted';
  text: string;
}

@Injectable({
  providedIn: 'root'
})
export class BiacAiVoiceService {
  readonly stateChanges$ = new Subject<VoiceStateSnapshot>();
  readonly transcriptChanges$ = new Subject<VoiceTranscriptEvent>();
  readonly dictationCompleted$ = new Subject<string>();

  isListening = false;
  speakingKey: string | null = null;
  errorMessage: string | null = null;

  private recognition: any = null;
  private recognitionEpoch = 0;
  private speakEpoch = 0;
  private activeUtterance: any = null;
  private basePrefix = '';
  private lastMergedTranscript = '';
  private hasDictationSpeech = false;
  private wasCancelled = false;
  private cachedVoices: any[] = [];

  constructor(private ngZone: NgZone) {
    this.initVoiceLoader();
  }

  get isRecognitionSupported(): boolean {
    return Boolean(this.getSpeechRecognitionCtor());
  }

  get isSynthesisSupported(): boolean {
    try {
      const win: any = typeof window !== 'undefined' ? window : null;
      return Boolean(
        win &&
          'speechSynthesis' in win &&
          win.speechSynthesis &&
          typeof win.SpeechSynthesisUtterance === 'function'
      );
    } catch (e) {
      return false;
    }
  }

  get isSecureContextAvailable(): boolean {
    try {
      const win: any = typeof window !== 'undefined' ? window : null;
      if (!win) {
        return false;
      }
      if ('isSecureContext' in win && win.isSecureContext === false) {
        return false;
      }
      return true;
    } catch (e) {
      return true;
    }
  }

  startDictation(existingInput: string): boolean {
    this.errorMessage = null;

    const SpeechRecognitionCtor = this.getSpeechRecognitionCtor();
    if (!SpeechRecognitionCtor) {
      this.errorMessage = 'Voice input is supported in Chrome and Edge.';
      this.emitState();
      return false;
    }

    if (!this.isSecureContextAvailable) {
      this.errorMessage = 'Microphone requires HTTPS (or localhost).';
      this.emitState();
      return false;
    }

    // Barge-in support: immediately silence AI audio before opening mic.
    this.stopSpeaking();
    this.abortDictation(true);

    this.basePrefix = existingInput ? String(existingInput) : '';
    this.lastMergedTranscript = this.basePrefix;
    this.hasDictationSpeech = false;
    this.wasCancelled = false;
    this.recognitionEpoch += 1;
    const epoch = this.recognitionEpoch;

    try {
      const rec = new SpeechRecognitionCtor();
      rec.lang = 'en-IN';
      rec.interimResults = true;
      rec.continuous = false;
      rec.maxAlternatives = 1;

      rec.onstart = () => {
        this.ngZone.run(() => {
          if (epoch !== this.recognitionEpoch) {
            return;
          }
          this.isListening = true;
          this.errorMessage = null;
          this.emitState();
        });
      };

      rec.onresult = (event: any) => {
        this.ngZone.run(() => {
          if (epoch !== this.recognitionEpoch || this.wasCancelled) {
            return;
          }
          const results = event && event.results ? event.results : null;
          if (!results) {
            return;
          }
          let finalPart = '';
          let interimPart = '';
          for (let i = 0; i < results.length; i++) {
            const result = results[i];
            if (!result || !result[0]) {
              continue;
            }
            const chunk = result[0].transcript ? String(result[0].transcript) : '';
            if (result.isFinal) {
              finalPart += chunk;
            } else {
              interimPart += chunk;
            }
          }

          const combinedDictation = (finalPart + interimPart).replace(/^\s+/, '');
          if (combinedDictation.trim().length > 0) {
            this.hasDictationSpeech = true;
          }
          const mergedText = this.mergePrefixAndTranscript(this.basePrefix, combinedDictation);
          this.lastMergedTranscript = mergedText;
          const allFinal = interimPart.length === 0 && finalPart.trim().length > 0;
          this.transcriptChanges$.next({
            text: mergedText,
            isFinal: allFinal
          });
        });
      };

      rec.onerror = (event: any) => {
        this.ngZone.run(() => {
          if (epoch !== this.recognitionEpoch) {
            return;
          }
          const code = event && event.error ? String(event.error).toLowerCase() : '';
          this.isListening = false;
          this.recognition = null;
          if (code === 'aborted' || this.wasCancelled) {
            this.emitState();
            return;
          }
          this.hasDictationSpeech = false;
          this.errorMessage = this.mapRecognitionError(code);
          this.emitState();
        });
      };

      rec.onend = () => {
        this.ngZone.run(() => {
          if (epoch !== this.recognitionEpoch) {
            return;
          }
          this.isListening = false;
          this.recognition = null;
          const finalQuery = this.lastMergedTranscript ? this.lastMergedTranscript.trim() : '';
          const shouldAutoSend = !this.wasCancelled && this.hasDictationSpeech && finalQuery.length > 0;
          this.hasDictationSpeech = false;
          this.emitState();
          if (shouldAutoSend) {
            this.dictationCompleted$.next(finalQuery);
          }
        });
      };

      this.recognition = rec;
      this.isListening = true;
      this.emitState();
      rec.start();
      return true;
    } catch (e) {
      this.isListening = false;
      this.recognition = null;
      this.errorMessage = 'Could not start microphone. Please check browser permissions and try again.';
      this.emitState();
      return false;
    }
  }

  stopDictation(): void {
    this.wasCancelled = false;
    const rec = this.recognition;
    if (!rec) {
      if (this.isListening) {
        this.isListening = false;
        this.emitState();
      }
      return;
    }
    try {
      rec.stop();
    } catch (e) {
      this.abortDictation(true);
    }
  }

  cancelDictation(): void {
    this.wasCancelled = true;
    this.hasDictationSpeech = false;
    const restorePrefix = this.basePrefix || '';
    this.abortDictation(true);
    this.transcriptChanges$.next({
      text: restorePrefix,
      isFinal: false
    });
  }

  abortDictation(silentCancel: boolean = true): void {
    if (silentCancel) {
      this.wasCancelled = true;
    }
    this.hasDictationSpeech = false;
    this.recognitionEpoch += 1;
    const rec = this.recognition;
    this.recognition = null;
    if (rec) {
      try {
        rec.onstart = null;
        rec.onresult = null;
        rec.onerror = null;
        rec.onend = null;
        rec.abort();
      } catch (e) {
        // Ignore browser abort errors during cleanup.
      }
    }
    if (this.isListening) {
      this.isListening = false;
      this.emitState();
    }
  }

  clearError(): void {
    if (this.errorMessage !== null) {
      this.errorMessage = null;
      this.emitState();
    }
  }

  getSpeechSummary(rawMarkdown: string): SpeechSummaryResult {
    return this.buildSpeechSummary(rawMarkdown);
  }

  speakMessage(key: string, markdownText: string): boolean {
    if (!this.isSynthesisSupported) {
      return false;
    }

    if (this.speakingKey === key) {
      this.stopSpeaking();
      return false;
    }

    const summary = this.buildSpeechSummary(markdownText);
    if (!summary.text) {
      this.stopSpeaking();
      return false;
    }

    this.abortDictation(true);
    this.cancelSynthesisOnly();

    this.speakEpoch += 1;
    const epoch = this.speakEpoch;

    try {
      const win: any = window;
      const UtteranceCtor = win.SpeechSynthesisUtterance;
      const utterance = new UtteranceCtor(summary.text);
      const preferredVoice = this.selectPreferredVoice(win.speechSynthesis);
      if (preferredVoice) {
        utterance.voice = preferredVoice;
        utterance.lang = preferredVoice.lang || 'en-IN';
      } else {
        utterance.lang = 'en-IN';
      }
      utterance.rate = 1.02;
      utterance.pitch = 1.0;

      utterance.onend = () => {
        this.ngZone.run(() => {
          if (epoch !== this.speakEpoch) {
            return;
          }
          this.activeUtterance = null;
          this.speakingKey = null;
          this.emitState();
        });
      };

      utterance.onerror = () => {
        this.ngZone.run(() => {
          if (epoch !== this.speakEpoch) {
            return;
          }
          this.activeUtterance = null;
          this.speakingKey = null;
          this.emitState();
        });
      };

      this.activeUtterance = utterance;
      this.speakingKey = key;
      this.errorMessage = null;
      this.emitState();
      win.speechSynthesis.speak(utterance);
      return true;
    } catch (e) {
      this.activeUtterance = null;
      this.speakingKey = null;
      this.emitState();
      return false;
    }
  }

  stopSpeaking(): void {
    this.speakEpoch += 1;
    this.cancelSynthesisOnly();
    if (this.speakingKey !== null) {
      this.speakingKey = null;
      this.emitState();
    }
  }

  stopAll(): void {
    this.abortDictation(true);
    this.stopSpeaking();
  }

  buildSpeechSummary(rawMarkdown: string): SpeechSummaryResult {
    if (!rawMarkdown || typeof rawMarkdown !== 'string') {
      return { text: '', isSummarized: false };
    }

    let working = rawMarkdown.replace(/\r\n?/g, '\n').trim();
    if (!working) {
      return { text: '', isSummarized: false };
    }

    let hasStructuredData = false;
    let hasTable = false;

    if (/```[\s\S]*?```/.test(working)) {
      hasStructuredData = true;
      working = working.replace(/```[\s\S]*?```/g, '\n__BIAC_OMITTED_BLOCK__\n');
    }

    const strippedTables = this.extractAndMarkMarkdownTables(working);
    if (strippedTables.hasTable) {
      hasStructuredData = true;
      hasTable = true;
      working = strippedTables.text;
    }

    const parsed = this.parseSpeechBlocks(working);
    const hasLongList = parsed.maxListLength >= 4 || parsed.totalListItems >= 4;

    if (!hasStructuredData && !hasLongList) {
      const cleanedFull = this.cleanMarkdownText(working);
      if (cleanedFull.length <= 550) {
        return { text: cleanedFull, isSummarized: false };
      }
      const truncated = this.truncateToSentences(cleanedFull, 480);
      return {
        text: truncated + ' The full details are shown on your screen.',
        isSummarized: true
      };
    }

    const closingCue = hasTable
      ? 'The full table is displayed on your screen.'
      : 'The full breakdown is displayed on your screen.';

    const preOmissionProse: string[] = [];
    for (let i = 0; i < parsed.blocks.length; i++) {
      const block = parsed.blocks[i];
      if (block.kind === 'omitted') {
        break;
      }
      if (block.kind === 'heading') {
        continue;
      }
      const cleanedPara = this.stripTrailingIntroClause(this.cleanMarkdownText(block.text));
      if (cleanedPara) {
        preOmissionProse.push(cleanedPara);
      }
    }

    if (
      preOmissionProse.length >= 2 &&
      this.isGenericMetaOpener(preOmissionProse[0]) &&
      /\d/.test(preOmissionProse[1])
    ) {
      preOmissionProse.shift();
    }

    const summaryBody = this.joinBoundedParagraphs(preOmissionProse, 450, 4);
    if (!summaryBody) {
      return {
        text: 'I have pulled up the requested details. ' + closingCue,
        isSummarized: true
      };
    }

    return {
      text: this.ensureSentencePunctuation(summaryBody) + ' ' + closingCue,
      isSummarized: true
    };
  }

  stripMarkdownForSpeech(raw: string): string {
    return this.buildSpeechSummary(raw).text;
  }

  private extractAndMarkMarkdownTables(raw: string): { text: string; hasTable: boolean } {
    const lines = raw.split('\n');
    const output: string[] = [];
    let hasTable = false;
    let i = 0;

    const isPipeRow = (line: string): boolean => {
      const trimmed = line.trim();
      if (!trimmed || trimmed.indexOf('|') === -1) {
        return false;
      }
      const pipeMatches = trimmed.match(/\|/g);
      return Boolean(pipeMatches && pipeMatches.length >= 2);
    };

    const isSeparatorRow = (line: string): boolean => {
      return /^\s*\|?(?:\s*:?-{2,}:?\s*\|)+\s*:?-{0,}:?\s*\|?\s*$/.test(line);
    };

    while (i < lines.length) {
      const cur = lines[i];
      const next = i + 1 < lines.length ? lines[i + 1] : '';
      const startsTable =
        isSeparatorRow(cur) ||
        (cur.indexOf('|') !== -1 && isSeparatorRow(next)) ||
        (isPipeRow(cur) && isPipeRow(next));

      if (!startsTable) {
        output.push(cur);
        i += 1;
        continue;
      }

      hasTable = true;
      output.push('__BIAC_OMITTED_BLOCK__');
      while (i < lines.length && (isPipeRow(lines[i]) || isSeparatorRow(lines[i]))) {
        i += 1;
      }
    }

    return { text: output.join('\n'), hasTable: hasTable };
  }

  private parseSpeechBlocks(raw: string): {
    blocks: ParsedSpeechBlock[];
    maxListLength: number;
    totalListItems: number;
  } {
    const lines = raw.split('\n');
    const blocks: ParsedSpeechBlock[] = [];
    let proseLines: string[] = [];
    let listItems: string[] = [];
    let maxListLength = 0;
    let totalListItems = 0;

    const flushProse = () => {
      if (proseLines.length > 0) {
        blocks.push({ kind: 'prose', text: proseLines.join(' ') });
        proseLines = [];
      }
    };

    const flushList = () => {
      if (listItems.length === 0) {
        return;
      }
      totalListItems += listItems.length;
      if (listItems.length > maxListLength) {
        maxListLength = listItems.length;
      }
      if (listItems.length >= 4 || totalListItems >= 4) {
        blocks.push({ kind: 'omitted', text: '' });
      } else {
        for (let idx = 0; idx < listItems.length; idx++) {
          blocks.push({ kind: 'prose', text: listItems[idx] });
        }
      }
      listItems = [];
    };

    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      const trimmed = line.trim();

      if (!trimmed) {
        flushProse();
        flushList();
        continue;
      }

      if (trimmed === '__BIAC_OMITTED_BLOCK__') {
        flushProse();
        flushList();
        blocks.push({ kind: 'omitted', text: '' });
        continue;
      }

      const headingMatch = trimmed.match(/^#{1,6}\s+(.+)$/);
      if (headingMatch) {
        flushProse();
        flushList();
        blocks.push({ kind: 'heading', text: headingMatch[1] });
        continue;
      }

      if (/^>\s?/.test(trimmed)) {
        flushList();
        proseLines.push(trimmed.replace(/^>\s?/, ''));
        continue;
      }

      const listMatch = trimmed.match(/^(?:[-*•]|\d+[.)])\s+(.+)$/);
      if (listMatch) {
        flushProse();
        listItems.push(listMatch[1]);
        continue;
      }

      flushList();
      proseLines.push(trimmed);
      if (trimmed.charAt(trimmed.length - 1) === ':') {
        flushProse();
      }
    }

    flushProse();
    flushList();

    return {
      blocks: blocks,
      maxListLength: maxListLength,
      totalListItems: totalListItems
    };
  }

  private cleanMarkdownText(raw: string): string {
    if (!raw) {
      return '';
    }
    let text = raw.replace(/__BIAC_OMITTED_BLOCK__/g, ' ');
    text = text.replace(/\[([^\]]+)\]\([^)]+\)/g, '$1');
    text = text.replace(/^\s*#{1,6}\s+/gm, '');
    text = text.replace(/^\s*>\s?/gm, '');
    text = text.replace(/^\s*(?:[-*•]|\d+[.)])\s+/gm, '');
    text = text.replace(/`([^`\n]+)`/g, '$1');
    text = text.replace(/\*\*\*([^*\n]+)\*\*\*/g, '$1');
    text = text.replace(/\*\*([^*\n]+)\*\*/g, '$1');
    text = text.replace(/__([^_\n]+)__/g, '$1');
    text = text.replace(/(^|[^\w*])\*([^*\n]+)\*(?!\*)/g, '$1$2');
    text = text.replace(/(^|[^\w_])_([^_\n]+)_(?!_)/g, '$1$2');
    text = text.replace(/\|/g, ', ');
    text = text.replace(/[*`#]/g, '');

    text = text
      .replace(/\n{2,}/g, '. ')
      .replace(/\n+/g, '. ')
      .replace(/\s+([,.;:!?])/g, '$1')
      .replace(/([.!?])\s*\./g, '$1')
      .replace(/[ \t]{2,}/g, ' ')
      .trim();

    return text;
  }

  private stripTrailingIntroClause(text: string): string {
    if (!text) {
      return '';
    }
    const trimmed = text.trim();
    if (!trimmed) {
      return '';
    }
    if (trimmed.charAt(trimmed.length - 1) === ':' && this.looksLikeListIntro(trimmed)) {
      const lastBreak = Math.max(
        trimmed.lastIndexOf('. '),
        trimmed.lastIndexOf('! '),
        trimmed.lastIndexOf('? ')
      );
      if (lastBreak === -1) {
        return '';
      }
      return trimmed.slice(0, lastBreak + 1).trim();
    }
    if (trimmed.charAt(trimmed.length - 1) === ':' && trimmed.length <= 120) {
      const lastBreak = Math.max(
        trimmed.lastIndexOf('. '),
        trimmed.lastIndexOf('! '),
        trimmed.lastIndexOf('? ')
      );
      if (lastBreak === -1) {
        return '';
      }
      return trimmed.slice(0, lastBreak + 1).trim();
    }
    return trimmed;
  }

  private looksLikeListIntro(sentence: string): boolean {
    const lower = sentence.toLowerCase();
    return (
      /\b(here (are|is)|below (are|is)|following|breakdown|summary|listed|includes|shown below|per unit|by unit)\b/.test(
        lower
      ) || lower.length <= 100
    );
  }

  private isGenericMetaOpener(text: string): boolean {
    const trimmed = text.trim();
    if (trimmed.length > 130) {
      return false;
    }
    return /^(here is|below is|this shows|the following|based on|i found)\b/i.test(trimmed);
  }

  private joinBoundedParagraphs(
    paragraphs: string[],
    maxChars: number,
    maxSentences: number
  ): string {
    if (!paragraphs || paragraphs.length === 0) {
      return '';
    }
    const selected: string[] = [];
    for (let i = 0; i < paragraphs.length && selected.length < 2; i++) {
      const p = paragraphs[i].trim();
      if (!p) {
        continue;
      }
      if (selected.length > 0 && selected.join(' ').length + 1 + p.length > maxChars) {
        break;
      }
      selected.push(p);
    }

    const joined = selected.join(' ').trim();
    if (!joined) {
      return '';
    }

    const sentences = joined.match(/[^.!?]+[.!?]+(?:\s|$)|[^.!?]+$/g);
    if (!sentences) {
      return joined.length <= maxChars ? joined : joined.slice(0, maxChars).trim();
    }

    let acc = '';
    let count = 0;
    for (let i = 0; i < sentences.length && count < maxSentences; i++) {
      const sent = sentences[i].trim();
      if (!sent) {
        continue;
      }
      const nextAcc = acc ? acc + ' ' + sent : sent;
      if (nextAcc.length > maxChars && acc.length > 0) {
        break;
      }
      acc = nextAcc;
      count += 1;
    }
    return acc || this.truncateToSentences(joined, maxChars);
  }

  private truncateToSentences(text: string, maxChars: number): string {
    if (text.length <= maxChars) {
      return this.ensureSentencePunctuation(text);
    }
    const sentences = text.match(/[^.!?]+[.!?]+(?:\s|$)|[^.!?]+$/g);
    if (!sentences) {
      return this.ensureSentencePunctuation(text.slice(0, maxChars).trim());
    }
    let out = '';
    for (let i = 0; i < sentences.length && i < 4; i++) {
      const s = sentences[i].trim();
      if (!s) {
        continue;
      }
      const candidate = out ? out + ' ' + s : s;
      if (candidate.length > maxChars && out.length > 0) {
        break;
      }
      out = candidate;
    }
    return this.ensureSentencePunctuation(out || text.slice(0, maxChars).trim());
  }

  private ensureSentencePunctuation(text: string): string {
    const trimmed = text.trim();
    if (!trimmed) {
      return '';
    }
    const last = trimmed.charAt(trimmed.length - 1);
    if (last === '.' || last === '!' || last === '?') {
      return trimmed;
    }
    return trimmed + '.';
  }

  private initVoiceLoader(): void {
    if (!this.isSynthesisSupported) {
      return;
    }
    try {
      const synth = (window as any).speechSynthesis;
      const initial = synth.getVoices ? synth.getVoices() : [];
      if (initial && initial.length > 0) {
        this.cachedVoices = initial;
      }
      if ('onvoiceschanged' in synth) {
        synth.onvoiceschanged = () => {
          try {
            const loaded = synth.getVoices ? synth.getVoices() : [];
            if (loaded && loaded.length > 0) {
              this.cachedVoices = loaded;
            }
          } catch (e) {
            // Ignore asynchronous voice list load errors.
          }
        };
      }
    } catch (e) {
      // Ignore browser voice initialization quirks.
    }
  }

  private scoreVoice(voice: any): number {
    if (!voice || !voice.lang) {
      return 0;
    }
    const lang = String(voice.lang).trim().toLowerCase().replace('_', '-');
    const name = voice.name ? String(voice.name).trim().toLowerCase() : '';
    const isPremium = /(natural|neural|online|google|wavenet|studio)/i.test(name);

    if (lang === 'en-in' || lang.indexOf('en-in-') === 0) {
      return isPremium ? 400 : 300;
    }
    if (lang.indexOf('en') === 0) {
      if (isPremium) {
        return lang === 'en-gb' || lang === 'en-us' ? 220 : 200;
      }
      return voice.default ? 150 : 100;
    }
    return 0;
  }

  private cancelSynthesisOnly(): void {
    this.activeUtterance = null;
    if (!this.isSynthesisSupported) {
      return;
    }
    try {
      (window as any).speechSynthesis.cancel();
    } catch (e) {
      // Ignore synthesis cancel failures during browser cleanup.
    }
  }

  private getSpeechRecognitionCtor(): any {
    try {
      const win: any = typeof window !== 'undefined' ? window : null;
      if (!win) {
        return null;
      }
      return win.SpeechRecognition || win.webkitSpeechRecognition || null;
    } catch (e) {
      return null;
    }
  }

  private selectPreferredVoice(synth: any): any {
    try {
      let voices: any[] = [];
      if (synth && typeof synth.getVoices === 'function') {
        voices = synth.getVoices() || [];
      }
      if ((!voices || voices.length === 0) && this.cachedVoices.length > 0) {
        voices = this.cachedVoices;
      }
      if (!voices || voices.length === 0) {
        return null;
      }
      this.cachedVoices = voices;

      let bestVoice: any = null;
      let bestScore = 0;
      for (let i = 0; i < voices.length; i++) {
        const candidate = voices[i];
        const score = this.scoreVoice(candidate);
        if (score > bestScore) {
          bestScore = score;
          bestVoice = candidate;
        }
      }
      return bestVoice;
    } catch (e) {
      return null;
    }
  }

  private mergePrefixAndTranscript(prefix: string, transcript: string): string {
    const cleanTranscript = transcript ? transcript.trim() : '';
    if (!prefix) {
      return cleanTranscript;
    }
    if (!cleanTranscript) {
      return prefix;
    }
    const needsSpace = prefix.trim().length > 0 && !/\s$/.test(prefix);
    return needsSpace ? prefix + ' ' + cleanTranscript : prefix + cleanTranscript;
  }

  private mapRecognitionError(code: string): string {
    if (code === 'not-allowed' || code === 'service-not-allowed') {
      return 'Microphone permission was denied. Please allow mic access in your browser.';
    }
    if (code === 'no-speech') {
      return 'No speech detected. Try again.';
    }
    if (code === 'audio-capture') {
      return 'No microphone was found. Please check your audio device.';
    }
    if (code === 'network') {
      return 'Voice recognition network error. Please try again.';
    }
    return 'Voice input could not complete. Please try again.';
  }

  private emitState(): void {
    this.stateChanges$.next({
      isListening: this.isListening,
      speakingKey: this.speakingKey,
      errorMessage: this.errorMessage
    });
  }
}
