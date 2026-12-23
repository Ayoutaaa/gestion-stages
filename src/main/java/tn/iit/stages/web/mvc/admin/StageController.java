package tn.iit.stages.web.mvc.admin;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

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

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.mvc.form.StageForm;
import tn.iit.stages.web.mvc.vue.StageSuivi;

@Controller
@RequestMapping("/admin/stages")
public class StageController {

    private final StageService stageService;
    private final SuiviService suiviService;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;

    public StageController(StageService stageService, SuiviService suiviService,
            EtudiantService etudiantService, EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String lister(@RequestParam(required = false) StatutStage statut, Model model) {
        LocalDate aujourdHui = LocalDate.now();
        model.addAttribute("stages", stageService.lister().stream()
                .filter(stage -> statut == null || stage.getStatut() == statut)
                .map(stage -> StageSuivi.de(stage, suiviService.listerEtapes(stage.getId()), aujourdHui))
                .toList());
        model.addAttribute("encadrants", StageSuivi.encadrants(etudiantService.lister()));
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutStage.values());
        return "admin/stages";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, Model model) {
        Stage stage = stageService.trouver(id);
        model.addAttribute("suivi", StageSuivi.de(stage, suiviService.listerEtapes(id), LocalDate.now()));
        model.addAttribute("stage", stage);
        model.addAttribute("reunions", suiviService.listerReunions(id));
        model.addAttribute("observations", suiviService.listerObservations(id));
        model.addAttribute("livrables", suiviService.listerLivrables(id));
        return "admin/stage";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new StageForm());
        return formulaire(model, null);
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") StageForm form, BindingResult erreurs, Model model,
            RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            return formulaire(model, null);
        }
        Stage stage;
        try {
            stage = stageService.creer(form.versStage(), form.getEtudiantId(), form.getEntrepriseId());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return formulaire(model, null);
        }
        redirection.addFlashAttribute("succes", "Stage ajouté");
        return "redirect:/admin/stages/" + stage.getId();
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        Stage stage = stageService.trouver(id);
        model.addAttribute("form", StageForm.depuis(stage));
        return formulaire(model, stage);
    }

    @PostMapping("/{id}/modifier")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") StageForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            return formulaire(model, stageService.trouver(id));
        }
        try {
            stageService.modifier(id, form.versStage(), form.getEntrepriseId());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return formulaire(model, stageService.trouver(id));
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées");
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/statut")
    public String changerStatut(@PathVariable Long id, @RequestParam StatutStage statut,
            RedirectAttributes redirection) {
        try {
            stageService.changerStatut(id, statut);
            redirection.addFlashAttribute("succes", "Statut du stage changé");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/soutenance")
    public String planifierSoutenance(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date,
            RedirectAttributes redirection) {
        try {
            stageService.planifierSoutenance(id, date);
            redirection.addFlashAttribute("succes", "Soutenance planifiée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        stageService.supprimer(id);
        redirection.addFlashAttribute("succes", "Stage supprimé");
        return "redirect:/admin/stages";
    }

    // À la création, seuls les étudiants sans stage sont proposés ; ensuite l'étudiant ne change plus
    private String formulaire(Model model, Stage stage) {
        Set<Long> dejaEnStage = stageService.lister().stream()
                .map(autre -> autre.getEtudiant().getId()).collect(Collectors.toSet());
        model.addAttribute("stage", stage);
        model.addAttribute("etudiants", stage != null ? List.of(stage.getEtudiant())
                : etudiantService.lister().stream()
                        .filter(etudiant -> !dejaEnStage.contains(etudiant.getId())).toList());
        model.addAttribute("entreprises", entrepriseService.lister());
        return "admin/stage-form";
    }
}
