package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.NotNull;

import tn.iit.stages.entity.StatutStage;

public record StatutSaisie(@NotNull(message = "Choisissez un statut") StatutStage statut) {
}
