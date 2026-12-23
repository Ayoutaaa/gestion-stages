package tn.iit.stages.web.mvc.etudiant;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.mvc.form.LivrableForm;
import tn.iit.stages.web.mvc.vue.StageSuivi;

@Controller
@RequestMapping("/etudiant")
public class EspaceEtudiantController {

    private static class SansStageException extends RuntimeException {

        private static final long serialVersionUID = 1L;
    }

    private final StageService stageService;
    private final SuiviService suiviService;

    public EspaceEtudiantController(StageService stageService, SuiviService suiviService) {
        this.stageService = stageService;
        this.suiviService = suiviService;
    }

    @GetMapping
    public String monStage(@AuthenticationPrincipal Utilisateur moi, Model model) {
        Stage stage = stageDe(moi);
        List<Etape> etapes = ajouterSuivi(stage, model);
        model.addAttribute("prochaineEtape", etapes.stream()
                .filter(etape -> etape.getAvancement() < 100).findFirst().orElse(null));
        model.addAttribute("prochaineReunion", suiviService.listerReunions(stage.getId()).stream()
                .filter(reunion -> reunion.getDateHeure().isAfter(LocalDateTime.now())).findFirst().orElse(null));
        model.addAttribute("dernierRetour", suiviService.listerObservations(stage.getId()).stream()
                .findFirst().orElse(null));
        return "etudiant/stage";
    }

    // ----- Avancement -----

    @GetMapping("/avancement")
    public String avancement(@AuthenticationPrincipal Utilisateur moi, Model model) {
        ajouterSuivi(stageDe(moi), model);
        return "etudiant/avancement";
    }

    @PostMapping("/avancement/{etapeId}")
    public String declarer(@PathVariable Long etapeId, @RequestParam int pourcentage,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        // L'étape doit appartenir au stage de l'étudiant connecté
        Etape etape = suiviService.listerEtapes(stageDe(moi).getId()).stream()
                .filter(candidate -> candidate.getId().equals(etapeId)).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Étape introuvable : " + etapeId));
        try {
            Etape declaree = suiviService.declarerAvancement(etapeId, pourcentage);
            redirection.addFlashAttribute("succes", declaree.getStatut() == StatutEtape.TERMINEE
                    ? "« " + etape.getTitre() + " » est terminée. Votre encadrant peut la valider."
                    : "Avancement enregistré : " + pourcentage + " %");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/avancement";
    }

    // ----- Livrables -----

    @GetMapping("/livrables")
    public String livrables(@AuthenticationPrincipal Utilisateur moi, Model model) {
        model.addAttribute("form", new LivrableForm());
        model.addAttribute("livrables", suiviService.listerLivrables(stageDe(moi).getId()));
        return "etudiant/livrables";
    }

    @PostMapping("/livrables")
    public String deposer(@AuthenticationPrincipal Utilisateur moi, @Valid @ModelAttribute("form") LivrableForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        Long stageId = stageDe(moi).getId();
        if (erreurs.hasErrors()) {
            model.addAttribute("livrables", suiviService.listerLivrables(stageId));
            return "etudiant/livrables";
        }
        Livrable livrable = new Livrable(form.getTitre(), form.getLien());
        livrable.setDescription(form.getDescription());
        suiviService.deposerLivrable(stageId, livrable);
        redirection.addFlashAttribute("succes", "Livrable déposé");
        return "redirect:/etudiant/livrables";
    }

    // ----- Retours de l'encadrant -----

    @GetMapping("/retours")
    public String retours(@AuthenticationPrincipal Utilisateur moi, Model model) {
        Stage stage = stageDe(moi);
        model.addAttribute("stage", stage);
        model.addAttribute("observations", suiviService.listerObservations(stage.getId()));
        model.addAttribute("reunions", suiviService.listerReunions(stage.getId()).reversed());
        return "etudiant/retours";
    }

    // ----- Outils -----

    // L'étudiant vient toujours de la session, jamais de l'adresse de la page
    private Stage stageDe(Utilisateur moi) {
        try {
            return stageService.trouverParEtudiant(moi.getPersonneId());
        } catch (RessourceIntrouvableException e) {
            throw new SansStageException();
        }
    }

    private List<Etape> ajouterSuivi(Stage stage, Model model) {
        List<Etape> etapes = suiviService.listerEtapes(stage.getId());
        model.addAttribute("stage", stage);
        model.addAttribute("suivi", StageSuivi.de(stage, etapes, LocalDate.now()));
        return etapes;
    }

    @ExceptionHandler(SansStageException.class)
    String sansStage(@AuthenticationPrincipal Utilisateur moi, Model model) {
        // Les attributs communs ne sont pas ajoutés après une exception
        model.addAttribute("moi", moi);
        return "etudiant/sans-stage";
    }
}
