package tn.iit.stages.dto.saisie;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record SoutenanceSaisie(@NotNull(message = "Choisissez la date de la soutenance") LocalDateTime date) {
}
