import { Component, computed, input } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { AbstractControl, FormControl, ReactiveFormsModule } from '@angular/forms';
import { map, startWith, switchMap } from 'rxjs';

export interface Choix {
  id: number;
  texte: string;
}

function messageDe(controle: AbstractControl): string | null {
  const erreurs = controle.errors;
  if (!erreurs || !controle.touched) {
    return null;
  }
  if (erreurs['serveur']) {
    return erreurs['serveur'];
  }
  if (erreurs['required']) {
    return 'Ce champ est obligatoire';
  }
  if (erreurs['email']) {
    return 'Écrivez une adresse email valide';
  }
  if (erreurs['minlength']) {
    return `Au moins ${erreurs['minlength'].requiredLength} caractères`;
  }
  if (erreurs['maxlength']) {
    return `${erreurs['maxlength'].requiredLength} caractères au maximum`;
  }
  return "Cette valeur n'est pas valide";
}

/** Un champ de formulaire : libellé, saisie, aide et erreur. Avec « choix », c'est une liste déroulante. */
@Component({
  selector: 'app-champ',
  imports: [ReactiveFormsModule],
  host: { class: 'champ' },
  template: `
    <label [for]="nom()">{{ libelle() }}</label>
    @if (choix(); as liste) {
      <select
        [id]="nom()"
        [formControl]="controle()"
        [attr.aria-invalid]="erreur() ? true : null"
        [attr.aria-describedby]="nom() + '-aide'"
      >
        <option value="">{{ invite() }}</option>
        @for (option of liste; track option.id) {
          <option [ngValue]="option.id">{{ option.texte }}</option>
        }
      </select>
    } @else if (type() === 'textarea') {
      <textarea
        rows="4"
        [id]="nom()"
        [formControl]="controle()"
        [attr.aria-invalid]="erreur() ? true : null"
        [attr.aria-describedby]="nom() + '-aide'"
      ></textarea>
    } @else {
      <input
        [type]="type()"
        [id]="nom()"
        [formControl]="controle()"
        [autocomplete]="type() === 'password' ? 'new-password' : 'off'"
        [attr.aria-invalid]="erreur() ? true : null"
        [attr.aria-describedby]="nom() + '-aide'"
      />
    }
    <p class="aide" [id]="nom() + '-aide'">
      @if (erreur(); as message) {
        <span class="faute">{{ message }}</span>
      } @else {
        {{ aide() }}
      }
    </p>
  `,
})
export class Champ {
  readonly nom = input.required<string>();
  readonly libelle = input.required<string>();
  readonly controle = input.required<FormControl>();
  readonly type = input<
    'text' | 'email' | 'tel' | 'url' | 'password' | 'date' | 'datetime-local' | 'textarea'
  >('text');
  readonly aide = input('');
  readonly choix = input<Choix[]>();
  readonly invite = input('Choisir');

  // Un contrôle prévient par « events » : on transforme ces événements en signal pour rafraîchir l'affichage
  private readonly etat = toSignal(
    toObservable(this.controle).pipe(
      switchMap((controle) =>
        controle.events.pipe(
          startWith(null),
          map(() => ({ message: messageDe(controle) })),
        ),
      ),
    ),
  );
  protected readonly erreur = computed(() => this.etat()?.message ?? null);
}
