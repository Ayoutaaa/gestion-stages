package tn.iit.stages.dto;

import java.util.List;

import tn.iit.stages.entity.StatutStage;

/** Les statistiques de l'administrateur. L'API donne les nombres, Angular dessine les graphiques. */
public record TableauDeBordDto(int total, int entreprises, int enCours, long enRetard, long avancementMoyen,
        int etudiants, long sansEncadrant, RendezVousDto prochaineReunion, List<ParStatut> parStatut,
        List<ParMois> etapesParMois, List<StageDto> stages) {

    public record ParStatut(StatutStage statut, long nombre) {
    }

    public record ParMois(String mois, long nombre, boolean actuel) {
    }
}
