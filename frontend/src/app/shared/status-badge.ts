import { Component, computed, input } from '@angular/core';

/** Colored label for a car or rental status, e.g. AVAILABLE, RESERVED, LATE. */
@Component({
  selector: 'app-status-badge',
  template: `<span class="badge" [class]="'badge-' + status().toLowerCase()">{{ label() }}</span>`,
})
export class StatusBadge {
  readonly status = input.required<string>();

  protected readonly label = computed(() => {
    const status = this.status();
    return status.charAt(0) + status.slice(1).toLowerCase();
  });
}
