import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localeFr from '@angular/common/locales/fr';
import {
  ApplicationConfig,
  inject,
  LOCALE_ID,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';

import { routes } from './app.routes';
import { intercepteurErreurs } from './coeur/erreurs';
import { Session } from './coeur/session';

registerLocaleData(localeFr);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(
      routes,
      // L'identifiant écrit dans l'adresse arrive directement dans l'input « id » de la page
      withComponentInputBinding(),
      withInMemoryScrolling({ scrollPositionRestoration: 'enabled' }),
    ),
    provideHttpClient(withInterceptors([intercepteurErreurs])),
    // Les dates s'affichent en français
    { provide: LOCALE_ID, useValue: 'fr' },
    // Avant la première page : demander à Spring Boot si quelqu'un est déjà connecté
    provideAppInitializer(() => inject(Session).charger()),
  ],
};
