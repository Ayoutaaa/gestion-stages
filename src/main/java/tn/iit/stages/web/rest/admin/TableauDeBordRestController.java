package tn.iit.stages.web.rest.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.RendezVousDto;
import tn.iit.stages.dto.StageDto;
import tn.iit.stages.dto.TableauDeBordDto;
import tn.iit.stages.dto.TableauDeBordDto.ParMois;
import tn.iit.stages.dto.TableauDeBordDto.ParStatut;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.mvc.vue.Courbe;
import tn.iit.stages.web.mvc.vue.StageSuivi;
import tn.iit.stages.web.rest.FicheStage;

@RestController
@RequestMapping("/api/admin/tableau-de-bord")
public class TableauDeBordRestController {

    private final StageService stageService;
    private final SuiviService suiviService;
    private final EtudiantService etudiantService;
    private final FicheStage fiche;

    public TableauDeBordRestController(StageService stageService, SuiviService suiviService,
            EtudiantService etudiantService, FicheStage fiche) {
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.etudiantService = etudiantService;
        this.fiche = fiche;
    }

    @GetMapping
    public TableauDeBordDto afficher() {
        List<StageSuivi> suivis = stageService.lister().stream().map(fiche::suivi).toList();
        List<StageSuivi> enCours = suivis.stream()
                .filter(suivi -> suivi.stage().getStatut() == StatutStage.EN_COURS).toList();
        List<Etudiant> etudiants = etudiantService.lister();
        Map<Long, String> encadrants = StageSuivi.encadrants(etudiants);
        List<LocalDate> dates = suivis.stream().flatMap(suivi -> suivi.etapes().stream())
                .map(Etape::getDateLimite).filter(Objects::nonNull).toList();

        return new TableauDeBordDto(
                suivis.size(),
                stageService.compterParEntreprise().size(),
                enCours.size(),
                enCours.stream().filter(StageSuivi::enRetard).count(),
                Math.round(enCours.stream().mapToInt(StageSuivi::avancement).average().orElse(0)),
                etudiants.size(),
                etudiants.stream().filter(etudiant -> etudiant.getEncadrant() == null).count(),
                prochaineReunion(suivis),
                Arrays.stream(StatutStage.values())
                        .map(statut -> new ParStatut(statut, stageService.compterParStatut(statut))).toList(),
                Courbe.parMois(dates, LocalDate.now()).points().stream()
                        .map(point -> new ParMois(point.nom(), point.nombre(), point.actuel())).toList(),
                suivis.stream().map(suivi -> StageDto.de(suivi, encadrants.get(suivi.etudiant().getId()))).toList());
    }

    private RendezVousDto prochaineReunion(List<StageSuivi> suivis) {
        LocalDateTime maintenant = LocalDateTime.now();
        return suivis.stream()
                .flatMap(suivi -> suiviService.listerReunions(suivi.stage().getId()).stream()
                        .map(reunion -> RendezVousDto.de(reunion, suivi.stage())))
                .filter(rendezVous -> rendezVous.reunion().dateHeure().isAfter(maintenant))
                .min(Comparator.comparing(rendezVous -> rendezVous.reunion().dateHeure()))
                .orElse(null);
    }
}
