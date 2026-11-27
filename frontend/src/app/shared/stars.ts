import { Component, computed, input } from '@angular/core';

const MAX_RATING = 5;

/** A 1-5 rating shown as stars, e.g. ★★★★☆ */
@Component({
  selector: 'app-stars',
  template: `<span class="stars" [attr.aria-label]="rating() + ' out of 5'">{{ stars() }}</span>`,
})
export class Stars {
  readonly rating = input.required<number>();

  protected readonly stars = computed(() => {
    const full = Math.round(this.rating());
    return '★'.repeat(full) + '☆'.repeat(MAX_RATING - full);
  });
}
