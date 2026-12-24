package tn.iit.stages.dto.saisie;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Etape;

public record EtapeSaisie(
        @NotBlank(message = "Écrivez le titre de l'étape")
        @Size(max = 150, message = "150 caractères au maximum") String titre,
        @Size(max = 1000, message = "1000 caractères au maximum") String description,
        LocalDate dateLimite) {

    public Etape versEtape(int ordre) {
        Etape etape = new Etape(titre, ordre, dateLimite);
        etape.setDescription(description);
        return etape;
    }
}
