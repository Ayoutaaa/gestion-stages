package tn.iit.stages.web.mvc.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.mvc.vue.Courbe;
import tn.iit.stages.web.mvc.vue.StageSuivi;

@Controller
public class TableauDeBordController {

    /** Une part de l'anneau des statuts ; « avant » est le nombre de stages déjà dessinés. */
    public record PartStatut(StatutStage statut, long nombre, long avant) {
    }

    public record RendezVous(Reunion reunion, Stage stage) {
    }

    private final StageService stageService;
    private final SuiviService suiviService;
    private final EtudiantService etudiantService;

    public TableauDeBordController(StageService stageService, SuiviService suiviService,
            EtudiantService etudiantService) {
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.etudiantService = etudiantService;
    }

    @GetMapping("/admin")
    public String afficher(Model model) {
        LocalDate aujourdHui = LocalDate.now();
        List<StageSuivi> suivis = stageService.lister().stream()
                .map(stage -> StageSuivi.de(stage, suiviService.listerEtapes(stage.getId()), aujourdHui))
                .toList();
        List<StageSuivi> enCours = suivis.stream()
                .filter(suivi -> suivi.stage().getStatut() == StatutStage.EN_COURS).toList();
        List<Etudiant> etudiants = etudiantService.lister();

        model.addAttribute("suivis", suivis);
        model.addAttribute("encadrants", StageSuivi.encadrants(etudiants));
        model.addAttribute("total", suivis.size());
        model.addAttribute("entreprises", stageService.compterParEntreprise().size());
        model.addAttribute("enCours", enCours.size());
        model.addAttribute("enRetard", enCours.stream().filter(StageSuivi::enRetard).count());
        model.addAttribute("avancementMoyen",
                Math.round(enCours.stream().mapToInt(StageSuivi::avancement).average().orElse(0)));
        model.addAttribute("etudiants", etudiants.size());
        model.addAttribute("sansEncadrant",
                etudiants.stream().filter(etudiant -> etudiant.getEncadrant() == null).count());
        model.addAttribute("reunion", prochaineReunion(suivis));
        model.addAttribute("parStatut", parStatut());
        model.addAttribute("courbe", Courbe.parMois(suivis.stream()
                .flatMap(suivi -> suivi.etapes().stream()).map(Etape::getDateLimite)
                .filter(Objects::nonNull).toList(), aujourdHui));
        return "admin/tableau-de-bord";
    }

    private List<PartStatut> parStatut() {
        List<PartStatut> parts = new ArrayList<>();
        long avant = 0;
        for (StatutStage statut : StatutStage.values()) {
            long nombre = stageService.compterParStatut(statut);
            parts.add(new PartStatut(statut, nombre, avant));
            avant += nombre;
        }
        return parts;
    }

    private RendezVous prochaineReunion(List<StageSuivi> suivis) {
        LocalDateTime maintenant = LocalDateTime.now();
        return suivis.stream()
                .flatMap(suivi -> suiviService.listerReunions(suivi.stage().getId()).stream()
                        .map(reunion -> new RendezVous(reunion, suivi.stage())))
                .filter(rendezVous -> rendezVous.reunion().getDateHeure().isAfter(maintenant))
                .min(Comparator.comparing(rendezVous -> rendezVous.reunion().getDateHeure()))
                .orElse(null);
    }
}
