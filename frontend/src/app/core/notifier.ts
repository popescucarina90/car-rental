import { Injectable, signal } from '@angular/core';
import { errorMessage } from './http-errors';

export interface Toast {
  id: number;
  kind: 'success' | 'error';
  text: string;
}

const TOAST_DURATION_MS = 6000;

/** Short messages shown in the corner of the page after an action. */
@Injectable({ providedIn: 'root' })
export class Notifier {
  private readonly items = signal<Toast[]>([]);
  private nextId = 0;

  readonly toasts = this.items.asReadonly();

  success(text: string): void {
    this.show('success', text);
  }

  /** Shows the message of an API error (e.g. a broken business rule). */
  error(error: unknown): void {
    this.show('error', errorMessage(error));
  }

  dismiss(id: number): void {
    this.items.update((toasts) => toasts.filter((toast) => toast.id !== id));
  }

  private show(kind: Toast['kind'], text: string): void {
    const id = ++this.nextId;
    this.items.update((toasts) => [...toasts, { id, kind, text }]);
    setTimeout(() => this.dismiss(id), TOAST_DURATION_MS);
  }
}
