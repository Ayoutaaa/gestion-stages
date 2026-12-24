import { Component, inject } from '@angular/core';

import { Messages } from '../coeur/messages';

/** La zone des messages, à placer sous le titre de chaque page. */
@Component({
  selector: 'app-messages',
  template: `
    <div class="messages" aria-live="polite">
      @if (messages.courant(); as message) {
        <p class="message" [class]="message.type">{{ message.texte }}</p>
      }
    </div>
  `,
})
export class ZoneMessages {
  protected readonly messages = inject(Messages);
}
