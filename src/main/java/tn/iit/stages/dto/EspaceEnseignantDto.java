package tn.iit.stages.dto;

import java.util.List;

/** La page d'accueil de l'enseignant. */
public record EspaceEnseignantDto(List<StageDto> stages, List<PersonneDto> sansStage, long demandesEnAttente,
        List<RendezVousDto> prochainesReunions) {
}
