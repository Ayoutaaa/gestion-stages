package tn.iit.stages.dto.saisie;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Stage;

public record StageSaisie(
        @NotBlank(message = "Écrivez le sujet du stage")
        @Size(max = 200, message = "200 caractères au maximum") String sujet,
        @Size(max = 2000, message = "2000 caractères au maximum") String description,
        @NotNull(message = "Choisissez la date de début") LocalDate dateDebut,
        @NotNull(message = "Choisissez la date de fin") LocalDate dateFin,
        @NotNull(message = "Choisissez un étudiant") Long etudiantId,
        @NotNull(message = "Choisissez une entreprise") Long entrepriseId) {

    // Le service ajoute ensuite l'étudiant et l'entreprise
    public Stage versStage() {
        Stage stage = new Stage(sujet, dateDebut, dateFin, null, null);
        stage.setDescription(description);
        return stage;
    }
}
