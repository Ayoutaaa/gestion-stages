package tn.iit.stages.web.rest.admin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.EtudiantSansStageDto;
import tn.iit.stages.dto.StageDetailDto;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.dto.saisie.SoutenanceSaisie;
import tn.iit.stages.dto.saisie.StageSaisie;
import tn.iit.stages.dto.saisie.StatutSaisie;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.web.mvc.vue.StageSuivi;
import tn.iit.stages.web.rest.FicheStage;

@RestController
@RequestMapping("/api/admin/stages")
public class StageRestController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final FicheStage fiche;

    public StageRestController(StageService stageService, EtudiantService etudiantService, FicheStage fiche) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.fiche = fiche;
    }

    @GetMapping
    public List<StageDto> lister(@RequestParam(required = false) StatutStage statut) {
        Map<Long, String> encadrants = StageSuivi.encadrants(etudiantService.lister());
        return stageService.lister().stream()
                .filter(stage -> statut == null || stage.getStatut() == statut)
                .map(stage -> fiche.resume(stage, encadrants.get(stage.getEtudiant().getId())))
                .toList();
    }

    @GetMapping("/{id}")
    public StageDetailDto trouver(@PathVariable Long id) {
        return fiche.complete(stageService.trouver(id));
    }

    // Les étudiants que le formulaire peut proposer : un étudiant a un seul stage
    @GetMapping("/etudiants-disponibles")
    public List<EtudiantSansStageDto> etudiantsDisponibles() {
        Set<Long> dejaEnStage = stageService.lister().stream()
                .map(stage -> stage.getEtudiant().getId()).collect(Collectors.toSet());
        return etudiantService.lister().stream()
                .filter(etudiant -> !dejaEnStage.contains(etudiant.getId()))
                .map(EtudiantSansStageDto::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageDetailDto creer(@Valid @RequestBody StageSaisie saisie) {
        return trouver(stageService.creer(saisie.versStage(), saisie.etudiantId(), saisie.entrepriseId()).getId());
    }

    // L'étudiant d'un stage ne change plus après la création
    @PutMapping("/{id}")
    public StageDetailDto modifier(@PathVariable Long id, @Valid @RequestBody StageSaisie saisie) {
        stageService.modifier(id, saisie.versStage(), saisie.entrepriseId());
        return trouver(id);
    }

    @PutMapping("/{id}/statut")
    public StageDetailDto changerStatut(@PathVariable Long id, @Valid @RequestBody StatutSaisie saisie) {
        stageService.changerStatut(id, saisie.statut());
        return trouver(id);
    }

    @PutMapping("/{id}/soutenance")
    public StageDetailDto planifierSoutenance(@PathVariable Long id, @Valid @RequestBody SoutenanceSaisie saisie) {
        stageService.planifierSoutenance(id, saisie.date());
        return trouver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        stageService.supprimer(id);
    }
}
