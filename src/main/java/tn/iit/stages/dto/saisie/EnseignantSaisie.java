package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Enseignant;

public record EnseignantSaisie(
        @NotBlank(message = "Écrivez le nom")
        @Size(max = 50, message = "50 caractères au maximum") String nom,
        @NotBlank(message = "Écrivez le prénom")
        @Size(max = 50, message = "50 caractères au maximum") String prenom,
        @NotBlank(message = "Écrivez l'email") @Email(message = "Écrivez une adresse email valide")
        @Size(max = 100, message = "100 caractères au maximum") String email,
        @Size(max = 20, message = "20 caractères au maximum") String telephone,
        @Size(max = 100, message = "100 caractères au maximum") String specialite,
        @NotBlank(message = "Choisissez un premier mot de passe", groups = Creation.class)
        @Size(min = 8, max = 72, message = "Entre 8 et 72 caractères") String motDePasse) {

    public Enseignant versEnseignant() {
        Enseignant enseignant = new Enseignant(nom, prenom, email, specialite);
        enseignant.setTelephone(telephone);
        return enseignant;
    }
}
