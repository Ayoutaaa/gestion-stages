package tn.iit.stages.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.web.mvc.vue.StageSuivi;

/** La fiche complète d'un stage : une seule requête suffit pour afficher toute la page. */
public record StageDetailDto(Long id, String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
        LocalDateTime dateSoutenance, StatutStage statut, StatutStage prochainStatut, boolean avancementOuvert,
        PersonneDto etudiant, String matricule, PersonneDto encadrant, EntrepriseDto entreprise,
        int avancement, long joursRestants, List<EtapeDto> etapes, List<ReunionDto> reunions,
        List<ObservationDto> observations, List<LivrableDto> livrables) {

    public static StageDetailDto de(StageSuivi suivi, List<Reunion> reunions, List<Observation> observations,
            List<Livrable> livrables) {
        Stage stage = suivi.stage();
        Etudiant etudiant = stage.getEtudiant();
        return new StageDetailDto(stage.getId(), stage.getSujet(), stage.getDescription(), stage.getDateDebut(),
                stage.getDateFin(), stage.getDateSoutenance(), stage.getStatut(), stage.getStatut().prochain(),
                stage.getStatut().accepteAvancement(), PersonneDto.de(etudiant), etudiant.getMatricule(),
                PersonneDto.de(etudiant.getEncadrant()), EntrepriseDto.de(stage.getEntreprise()),
                suivi.avancement(), suivi.joursRestants(),
                suivi.etapes().stream().map(EtapeDto::de).toList(),
                reunions.stream().map(ReunionDto::de).toList(),
                observations.stream().map(ObservationDto::de).toList(),
                livrables.stream().map(LivrableDto::de).toList());
    }
}
