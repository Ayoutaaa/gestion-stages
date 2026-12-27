package tn.iit.stages.web.mvc.admin;

import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;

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

import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.web.mvc.form.EntrepriseForm;

@Controller
@RequestMapping("/admin/entreprises")
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    public EntrepriseController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    // Rappel affiché sous le formulaire
    @ModelAttribute("inscrits")
    List<Entreprise> inscrits() {
        return entrepriseService.lister().stream().limit(8).toList();
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String recherche, Model model) {
        String texte = recherche.trim().toLowerCase();
        List<Entreprise> resultats = entrepriseService.lister().stream()
                .filter(entreprise -> (entreprise.getNom() + " " + Objects.toString(entreprise.getSecteur(), ""))
                        .toLowerCase().contains(texte))
                .toList();
        model.addAttribute("entreprises", resultats);
        model.addAttribute("recherche", recherche);
        return "admin/entreprises";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("form", new EntrepriseForm());
        return "admin/entreprise-form";
    }

    @PostMapping("/nouvelle")
    public String creer(@Valid @ModelAttribute("form") EntrepriseForm form, BindingResult erreurs,
            RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            return "admin/entreprise-form";
        }
        try {
            entrepriseService.creer(form.versEntreprise());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "admin/entreprise-form";
        }
        redirection.addFlashAttribute("succes", "Entreprise ajoutée");
        return "redirect:/admin/entreprises";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", EntrepriseForm.depuis(entrepriseService.trouver(id)));
        model.addAttribute("id", id);
        return "admin/entreprise-form";
    }

    @PostMapping("/{id}/modifier")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") EntrepriseForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (erreurs.hasErrors()) {
            return "admin/entreprise-form";
        }
        try {
            entrepriseService.modifier(id, form.versEntreprise());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "admin/entreprise-form";
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées");
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            entrepriseService.supprimer(id);
            redirection.addFlashAttribute("succes", "Entreprise supprimée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/entreprises";
    }
}
