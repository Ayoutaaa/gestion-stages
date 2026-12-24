package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.NotNull;

public record EncadrantSaisie(@NotNull(message = "Choisissez un enseignant") Long enseignantId) {
}
