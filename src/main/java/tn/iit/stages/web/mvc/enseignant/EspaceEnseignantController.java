package tn.iit.stages.web.mvc.enseignant;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.mvc.form.EtapeForm;
import tn.iit.stages.web.mvc.form.ObservationForm;
import tn.iit.stages.web.mvc.form.ReunionForm;
import tn.iit.stages.web.mvc.vue.StageSuivi;

@Controller
@RequestMapping("/enseignant")
public class EspaceEnseignantController {

    /** Une réunion avec le stage concerné, pour l'agenda. */
    public record RendezVous(Reunion reunion, Stage stage) {
    }

    // Annuler ou réactiver un stage reste réservé à l'administrateur
    private static final Set<StatutStage> STATUTS_PERMIS = Set.of(
            StatutStage.DEMARRE, StatutStage.EN_COURS, StatutStage.PRET_SOUTENANCE, StatutStage.SOUTENU);

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final SuiviService suiviService;
    private final DemandeService demandeService;

    public EspaceEnseignantController(EtudiantService etudiantService, StageService stageService,
            SuiviService suiviService, DemandeService demandeService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.demandeService = demandeService;
    }

    // ----- Consulter -----

    @GetMapping
    public String mesEtudiants(@AuthenticationPrincipal Utilisateur moi, Model model) {
        LocalDate aujourdHui = LocalDate.now();
        List<StageSuivi> suivis = stageService.listerParEncadrant(moi.getPersonneId()).stream()
                .map(stage -> StageSuivi.de(stage, suiviService.listerEtapes(stage.getId()), aujourdHui))
                .toList();
        Set<Long> enStage = suivis.stream().map(suivi -> suivi.etudiant().getId()).collect(Collectors.toSet());
        model.addAttribute("suivis", suivis);
        model.addAttribute("sansStage", etudiantService.listerParEncadrant(moi.getPersonneId()).stream()
                .filter(etudiant -> !enStage.contains(etudiant.getId())).toList());
        model.addAttribute("demandesEnAttente", demandeService.compterEnAttente(moi.getPersonneId()));
        model.addAttribute("aValider", suivis.stream().mapToLong(StageSuivi::aValider).sum());
        model.addAttribute("prochaines", agenda(moi).stream()
                .filter(rendezVous -> rendezVous.reunion().getDateHeure().isAfter(LocalDateTime.now()))
                .limit(4).toList());
        return "enseignant/etudiants";
    }

    @GetMapping("/reunions")
    public String reunions(@AuthenticationPrincipal Utilisateur moi, Model model) {
        LocalDateTime maintenant = LocalDateTime.now();
        List<RendezVous> agenda = agenda(moi);
        model.addAttribute("aVenir", agenda.stream()
                .filter(rendezVous -> rendezVous.reunion().getDateHeure().isAfter(maintenant)).toList());
        model.addAttribute("passees", agenda.reversed().stream()
                .filter(rendezVous -> !rendezVous.reunion().getDateHeure().isAfter(maintenant)).toList());
        return "enseignant/reunions";
    }

    @GetMapping("/stages/{id}")
    public String stage(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi, Model model) {
        return fiche(monStage(id, moi), model, null);
    }

    // ----- Cycle de vie du stage -----

    @PostMapping("/stages/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutStage statut,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        monStage(id, moi);
        try {
            if (!STATUTS_PERMIS.contains(statut)) {
                throw new RegleMetierException("Ce changement est réservé à l'administrateur");
            }
            stageService.changerStatut(id, statut);
            redirection.addFlashAttribute("succes", "Statut du stage changé");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{id}/soutenance")
    public String planifierSoutenance(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        monStage(id, moi);
        try {
            stageService.planifierSoutenance(id, date);
            redirection.addFlashAttribute("succes", "Soutenance planifiée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{id}/rejeter")
    public String rejeter(@PathVariable Long id, @RequestParam(required = false) String motif,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        Stage stage = monStage(id, moi);
        try {
            demandeService.rejeterAffectation(id, motif);
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
            return "redirect:/enseignant/stages/" + id;
        }
        // La fiche n'est plus accessible : le stage n'est plus suivi par cet enseignant
        redirection.addFlashAttribute("succes", "Vous n'encadrez plus " + stage.getEtudiant().getNomComplet());
        return "redirect:/enseignant";
    }

    // ----- Étapes -----

    @PostMapping("/stages/{id}/etapes")
    public String ajouterEtape(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi,
            @Valid @ModelAttribute("etapeForm") EtapeForm form, BindingResult erreurs, Model model,
            RedirectAttributes redirection) {
        Stage stage = monStage(id, moi);
        if (erreurs.hasErrors()) {
            return fiche(stage, model, "etape");
        }
        int ordre = suiviService.listerEtapes(id).stream().mapToInt(Etape::getOrdre).max().orElse(0) + 1;
        Etape etape = new Etape(form.getTitre(), ordre, form.getDateLimite());
        etape.setDescription(form.getDescription());
        try {
            suiviService.ajouterEtape(id, etape);
            redirection.addFlashAttribute("succes", "Étape ajoutée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}/valider")
    public String validerEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        monStage(id, moi);
        monEtape(id, etapeId);
        try {
            suiviService.validerEtape(etapeId);
            redirection.addFlashAttribute("succes", "Étape validée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/stages/" + id;
    }

    @GetMapping("/stages/{id}/etapes/{etapeId}")
    public String modifierEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @AuthenticationPrincipal Utilisateur moi, Model model) {
        model.addAttribute("stage", monStage(id, moi));
        model.addAttribute("etapeForm", EtapeForm.depuis(monEtape(id, etapeId)));
        model.addAttribute("etapeId", etapeId);
        return "enseignant/etape-form";
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}")
    public String enregistrerEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @AuthenticationPrincipal Utilisateur moi, @Valid @ModelAttribute("etapeForm") EtapeForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        Stage stage = monStage(id, moi);
        monEtape(id, etapeId);
        if (erreurs.hasErrors()) {
            model.addAttribute("stage", stage);
            model.addAttribute("etapeId", etapeId);
            return "enseignant/etape-form";
        }
        try {
            suiviService.modifierEtape(etapeId, form.getTitre(), form.getDescription(), form.getDateLimite());
            redirection.addFlashAttribute("succes", "Étape enregistrée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}/supprimer")
    public String supprimerEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        monStage(id, moi);
        monEtape(id, etapeId);
        try {
            suiviService.supprimerEtape(etapeId);
            redirection.addFlashAttribute("succes", "Étape supprimée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/stages/" + id;
    }

    // ----- Observations -----

    @PostMapping("/stages/{id}/observations")
    public String ajouterObservation(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi,
            @Valid @ModelAttribute("observationForm") ObservationForm form, BindingResult erreurs, Model model,
            RedirectAttributes redirection) {
        Stage stage = monStage(id, moi);
        if (erreurs.hasErrors()) {
            return fiche(stage, model, "observation");
        }
        suiviService.ajouterObservation(id, new Observation(form.getType(), form.getContenu()));
        redirection.addFlashAttribute("succes", "Retour envoyé à " + stage.getEtudiant().getPrenom());
        return "redirect:/enseignant/stages/" + id;
    }

    // ----- Réunions -----

    @PostMapping("/stages/{id}/reunions")
    public String ajouterReunion(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi,
            @Valid @ModelAttribute("reunionForm") ReunionForm form, BindingResult erreurs, Model model,
            RedirectAttributes redirection) {
        Stage stage = monStage(id, moi);
        if (erreurs.hasErrors()) {
            return fiche(stage, model, "reunion");
        }
        suiviService.ajouterReunion(id, form.versReunion());
        redirection.addFlashAttribute("succes", "Réunion planifiée");
        return "redirect:/enseignant/stages/" + id;
    }

    @GetMapping("/stages/{id}/reunions/{reunionId}")
    public String modifierReunion(@PathVariable Long id, @PathVariable Long reunionId,
            @AuthenticationPrincipal Utilisateur moi, Model model) {
        model.addAttribute("stage", monStage(id, moi));
        model.addAttribute("form", ReunionForm.depuis(maReunion(id, reunionId)));
        model.addAttribute("reunionId", reunionId);
        return "enseignant/reunion-form";
    }

    @PostMapping("/stages/{id}/reunions/{reunionId}")
    public String enregistrerReunion(@PathVariable Long id, @PathVariable Long reunionId,
            @AuthenticationPrincipal Utilisateur moi, @Valid @ModelAttribute("form") ReunionForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        Stage stage = monStage(id, moi);
        maReunion(id, reunionId);
        if (erreurs.hasErrors()) {
            model.addAttribute("stage", stage);
            model.addAttribute("reunionId", reunionId);
            return "enseignant/reunion-form";
        }
        suiviService.modifierReunion(reunionId, form.versReunion());
        redirection.addFlashAttribute("succes", "Réunion enregistrée");
        return "redirect:/enseignant/stages/" + id;
    }

    @PostMapping("/stages/{id}/reunions/{reunionId}/supprimer")
    public String supprimerReunion(@PathVariable Long id, @PathVariable Long reunionId,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        monStage(id, moi);
        maReunion(id, reunionId);
        suiviService.supprimerReunion(reunionId);
        redirection.addFlashAttribute("succes", "Réunion supprimée");
        return "redirect:/enseignant/stages/" + id;
    }

    // ----- Outils -----

    // Un enseignant ne voit que les stages de ses étudiants : les autres sont « introuvables »
    private Stage monStage(Long id, Utilisateur moi) {
        Stage stage = stageService.trouver(id);
        Enseignant encadrant = stage.getEtudiant().getEncadrant();
        if (encadrant == null || !Objects.equals(encadrant.getId(), moi.getPersonneId())) {
            throw new RessourceIntrouvableException("Stage introuvable : " + id);
        }
        return stage;
    }

    private Etape monEtape(Long stageId, Long etapeId) {
        return suiviService.listerEtapes(stageId).stream()
                .filter(etape -> etape.getId().equals(etapeId)).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Étape introuvable : " + etapeId));
    }

    private Reunion maReunion(Long stageId, Long reunionId) {
        return suiviService.listerReunions(stageId).stream()
                .filter(reunion -> reunion.getId().equals(reunionId)).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion introuvable : " + reunionId));
    }

    private List<RendezVous> agenda(Utilisateur moi) {
        return stageService.listerParEncadrant(moi.getPersonneId()).stream()
                .flatMap(stage -> suiviService.listerReunions(stage.getId()).stream()
                        .map(reunion -> new RendezVous(reunion, stage)))
                .sorted(Comparator.comparing(rendezVous -> rendezVous.reunion().getDateHeure()))
                .toList();
    }

    // « ouvert » garde déplié le formulaire qui contient une erreur
    private String fiche(Stage stage, Model model, String ouvert) {
        Long id = stage.getId();
        model.addAttribute("stage", stage);
        model.addAttribute("suivi", StageSuivi.de(stage, suiviService.listerEtapes(id), LocalDate.now()));
        model.addAttribute("reunions", suiviService.listerReunions(id));
        model.addAttribute("observations", suiviService.listerObservations(id));
        model.addAttribute("livrables", suiviService.listerLivrables(id));
        model.addAttribute("ouvert", ouvert);
        if (!model.containsAttribute("etapeForm")) {
            model.addAttribute("etapeForm", new EtapeForm());
        }
        if (!model.containsAttribute("reunionForm")) {
            model.addAttribute("reunionForm", new ReunionForm());
        }
        if (!model.containsAttribute("observationForm")) {
            model.addAttribute("observationForm", new ObservationForm());
        }
        return "enseignant/stage";
    }
}
