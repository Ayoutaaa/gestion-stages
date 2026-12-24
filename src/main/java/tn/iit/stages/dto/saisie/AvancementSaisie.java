package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.NotNull;

/** Le service vérifie que le pourcentage est entre 0 et 100. */
public record AvancementSaisie(@NotNull(message = "Choisissez un pourcentage") Integer pourcentage) {
}
