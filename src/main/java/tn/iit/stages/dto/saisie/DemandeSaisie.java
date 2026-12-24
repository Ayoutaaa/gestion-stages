package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DemandeSaisie(
        @NotNull(message = "Choisissez un enseignant") Long enseignantId,
        @Size(max = 1000, message = "1000 caractères au maximum") String message) {
}
