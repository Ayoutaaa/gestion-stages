package tn.iit.stages.dto;

import java.util.List;

/** La page « Encadrement » de l'étudiant. « encadrant » est vide tant qu'aucun enseignant n'a accepté. */
public record EncadrementDto(EnseignantDto encadrant, List<DemandeEnvoyeeDto> demandes,
        List<Choix> enseignants) {

    /** Un enseignant à qui l'étudiant peut écrire. */
    public record Choix(Long id, String nomComplet, String specialite) {
    }
}
