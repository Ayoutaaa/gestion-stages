package tn.iit.stages.dto.saisie;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Reunion;

public record ReunionSaisie(
        @NotNull(message = "Choisissez la date et l'heure") LocalDateTime dateHeure,
        @Size(max = 255, message = "255 caractères au maximum") String lieu,
        @Size(max = 500, message = "500 caractères au maximum") String ordreDuJour,
        @Size(max = 2000, message = "2000 caractères au maximum") String compteRendu) {

    public Reunion versReunion() {
        Reunion reunion = new Reunion(dateHeure, lieu, ordreDuJour);
        reunion.setCompteRendu(compteRendu);
        return reunion;
    }
}
