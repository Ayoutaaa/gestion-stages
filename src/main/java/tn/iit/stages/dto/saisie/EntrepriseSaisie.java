package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Entreprise;

public record EntrepriseSaisie(
        @NotBlank(message = "Écrivez le nom de l'entreprise")
        @Size(max = 100, message = "100 caractères au maximum") String nom,
        @Size(max = 100, message = "100 caractères au maximum") String secteur,
        @Size(max = 255, message = "255 caractères au maximum") String adresse,
        @Email(message = "Écrivez une adresse email valide")
        @Size(max = 100, message = "100 caractères au maximum") String email,
        @Size(max = 20, message = "20 caractères au maximum") String telephone) {

    public Entreprise versEntreprise() {
        Entreprise entreprise = new Entreprise(nom, secteur, adresse);
        entreprise.setEmail(email);
        entreprise.setTelephone(telephone);
        return entreprise;
    }
}
