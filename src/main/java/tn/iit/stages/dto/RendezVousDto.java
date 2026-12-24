package tn.iit.stages.dto;

import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;

/** Une réunion avec le stage et l'étudiant concernés, pour l'agenda. */
public record RendezVousDto(Long stageId, String etudiant, ReunionDto reunion) {

    public static RendezVousDto de(Reunion reunion, Stage stage) {
        return new RendezVousDto(stage.getId(), stage.getEtudiant().getNomComplet(), ReunionDto.de(reunion));
    }
}
