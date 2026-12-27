package tn.iit.stages.web.mvc.admin;

import java.util.List;
import java.util.Objects;
import java.util.Map;
import java.util.stream.Collectors;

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

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.web.mvc.form.EnseignantForm;

@Controller
@RequestMapping("/admin/enseignants")
public class EnseignantController {

    private final EnseignantService enseignantService;
    private final EtudiantService etudiantService;
    private final CompteService compteService;

    public EnseignantController(EnseignantService enseignantService, EtudiantService etudiantService,
            CompteService compteService) {
        this.enseignantService = enseignantService;
        this.etudiantService = etudiantService;
        this.compteService = compteService;
    }

    // Les noms des étudiants de chaque enseignant, d'après son identifiant
    @ModelAttribute("etudiantsSuivis")
    Map<Long, String> etudiantsSuivis() {
        return etudiantService.lister().stream().filter(etudiant -> etudiant.getEncadrant() != null)
                .collect(Collectors.groupingBy(etudiant -> etudiant.getEncadrant().getId(),
                        Collectors.mapping(Etudiant::getNomComplet, Collectors.joining(", "))));
    }

    // Rappel affiché sous le formulaire
    @ModelAttribute("inscrits")
    List<Enseignant> inscrits() {
        return enseignantService.lister().stream().limit(8).toList();
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String recherche, Model model) {
        String texte = recherche.trim().toLowerCase();
        List<Enseignant> resultats = enseignantService.lister().stream()
                .filter(enseignant -> (enseignant.getNomComplet() + " " + Objects.toString(enseignant.getSpecialite(), "")).toLowerCase().contains(texte))
                .toList();
        model.addAttribute("enseignants", resultats);
        model.addAttribute("recherche", recherche);
        model.addAttribute("avecCompte", compteService.personnesAvecCompte(Role.ENSEIGNANT));
        return "admin/enseignants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EnseignantForm());
        return "admin/enseignant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EnseignantForm form, BindingResult erreurs,
            RedirectAttributes redirection) {
        if (form.getMotDePasse() == null) {
            erreurs.rejectValue("motDePasse", "obligatoire", "Choisissez un premier mot de passe");
        }
        if (erreurs.hasErrors()) {
            return "admin/enseignant-form";
        }
        try {
            compteService.inscrireEnseignant(form.versEnseignant(), form.getMotDePasse());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "admin/enseignant-form";
        }
        redirection.addFlashAttribute("succes", "Enseignant ajouté");
        return "redirect:/admin/enseignants";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", EnseignantForm.depuis(enseignantService.trouver(id)));
        model.addAttribute("id", id);
        return "admin/enseignant-form";
    }

    @PostMapping("/{id}/modifier")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") EnseignantForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (erreurs.hasErrors()) {
            return "admin/enseignant-form";
        }
        try {
            compteService.modifierEnseignant(id, form.versEnseignant(), form.getMotDePasse());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "admin/enseignant-form";
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées");
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            compteService.supprimerEnseignant(id);
            redirection.addFlashAttribute("succes", "Enseignant supprimé");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/enseignants";
    }
}
