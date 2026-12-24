import { DatePipe } from '@angular/common';
import { Component, input } from '@angular/core';

/** Le jour d'une réunion, dessiné comme une page de calendrier. */
@Component({
  selector: 'app-calendrier',
  imports: [DatePipe],
  host: { class: 'calendrier' },
  template: `
    <span class="jour">{{ date() | date: 'd' }}</span>
    <span>{{ date() | date: 'MMM' }}</span>
  `,
})
export class Calendrier {
  readonly date = input.required<string>();
}
