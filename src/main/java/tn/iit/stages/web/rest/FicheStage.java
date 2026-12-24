package tn.iit.stages.web.rest;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import tn.iit.stages.dto.StageDetailDto;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.mvc.vue.StageSuivi;

/** Rassemble un stage et son suivi. Les trois rôles utilisent la même fiche. */
@Component
public class FicheStage {

    private final SuiviService suiviService;

    public FicheStage(SuiviService suiviService) {
        this.suiviService = suiviService;
    }

    public StageSuivi suivi(Stage stage) {
        return StageSuivi.de(stage, suiviService.listerEtapes(stage.getId()), LocalDate.now());
    }

    public StageDto resume(Stage stage, String encadrant) {
        return StageDto.de(suivi(stage), encadrant);
    }

    public StageDetailDto complete(Stage stage) {
        Long id = stage.getId();
        return StageDetailDto.de(suivi(stage), suiviService.listerReunions(id), suiviService.listerObservations(id),
                suiviService.listerLivrables(id));
    }
}
