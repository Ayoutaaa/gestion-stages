package tn.iit.stages.dto;

import java.time.LocalDateTime;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutDemande;

/** Une demande vue par l'enseignant. « sujet » et « entreprise » sont vides si l'étudiant n'a pas de stage. */
public record DemandeRecueDto(Long id, PersonneDto etudiant, String matricule, String filiere, String sujet,
        String entreprise, String message, StatutDemande statut, String motif, LocalDateTime dateDemande) {

    public static DemandeRecueDto de(DemandeEncadrement demande, Stage stage) {
        Etudiant etudiant = demande.getEtudiant();
        return new DemandeRecueDto(demande.getId(), PersonneDto.de(etudiant), etudiant.getMatricule(),
                etudiant.getFiliere(), stage == null ? null : stage.getSujet(),
                stage == null ? null : stage.getEntreprise().getNom(), demande.getMessage(), demande.getStatut(),
                demande.getMotif(), demande.getDateDemande());
    }
}
