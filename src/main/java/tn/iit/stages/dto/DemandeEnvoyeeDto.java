package tn.iit.stages.dto;

import java.time.LocalDateTime;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.StatutDemande;

/** Une demande vue par l'étudiant qui l'a envoyée. */
public record DemandeEnvoyeeDto(Long id, String enseignant, String message, StatutDemande statut, String motif,
        LocalDateTime dateDemande) {

    public static DemandeEnvoyeeDto de(DemandeEncadrement demande) {
        return new DemandeEnvoyeeDto(demande.getId(), demande.getEnseignant().getNomComplet(), demande.getMessage(),
                demande.getStatut(), demande.getMotif(), demande.getDateDemande());
    }
}
