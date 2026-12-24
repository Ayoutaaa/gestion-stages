import { DOCUMENT } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { Messages } from '../coeur/messages';
import { Session } from '../coeur/session';
import { Escalier } from './escalier';

@Component({
  selector: 'app-connexion',
  imports: [Escalier, ReactiveFormsModule],
  templateUrl: './connexion.html',
})
export class Connexion {
  private readonly session = inject(Session);
  private readonly router = inject(Router);
  protected readonly messages = inject(Messages);

  protected readonly envoi = signal(false);
  protected readonly formulaire = inject(FormBuilder).nonNullable.group({
    email: ['', Validators.required],
    motDePasse: ['', Validators.required],
  });

  constructor() {
    // Cette page a un fond différent : la classe est sur <body>, comme dans la page SSR
    const page = inject(DOCUMENT).body;
    page.classList.add('affiche');
    inject(DestroyRef).onDestroy(() => page.classList.remove('affiche'));
  }

  protected connecter(): void {
    if (this.formulaire.invalid || this.envoi()) {
      this.messages.erreur('Écrivez votre email et votre mot de passe.');
      return;
    }
    const { email, motDePasse } = this.formulaire.getRawValue();
    this.envoi.set(true);
    this.session.connecter(email, motDePasse).subscribe({
      next: () => this.router.navigate(['/']),
      error: (erreur: HttpErrorResponse) => {
        this.envoi.set(false);
        if (erreur.status === 401) {
          this.messages.erreur('Email ou mot de passe incorrect. Vérifiez-les et réessayez.');
        }
      },
    });
  }
}
