package tn.iit.stages.dto;

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.web.mvc.vue.StageSuivi;

/** Un stage dans une liste. Le calcul de l'avancement et du retard est celui des pages SSR. */
public record StageDto(Long id, String sujet, String etudiant, String entreprise, String encadrant,
        StatutStage statut, int avancement, boolean enRetard, long aValider) {

    public static StageDto de(StageSuivi suivi, String encadrant) {
        Stage stage = suivi.stage();
        return new StageDto(stage.getId(), stage.getSujet(), stage.getEtudiant().getNomComplet(),
                stage.getEntreprise().getNom(), encadrant, stage.getStatut(), suivi.avancement(), suivi.enRetard(),
                suivi.aValider());
    }
}
