package tn.iit.stages.web.mvc.admin;

import java.util.List;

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

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.web.mvc.form.EtudiantForm;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final CompteService compteService;

    public EtudiantController(EtudiantService etudiantService, EnseignantService enseignantService,
            CompteService compteService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.compteService = compteService;
    }

    // Rappel affiché sous le formulaire
    @ModelAttribute("inscrits")
    List<Etudiant> inscrits() {
        return etudiantService.lister().stream().limit(8).toList();
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String recherche, Model model) {
        String texte = recherche.trim().toLowerCase();
        List<Etudiant> resultats = etudiantService.lister().stream()
                .filter(etudiant -> (etudiant.getNomComplet() + " " + etudiant.getMatricule()).toLowerCase().contains(texte))
                .toList();
        model.addAttribute("etudiants", resultats);
        model.addAttribute("recherche", recherche);
        model.addAttribute("avecCompte", compteService.personnesAvecCompte(Role.ETUDIANT));
        model.addAttribute("enseignants", enseignantService.lister());
        return "admin/etudiants";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("form", new EtudiantForm());
        return "admin/etudiant-form";
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("form") EtudiantForm form, BindingResult erreurs,
            RedirectAttributes redirection) {
        if (form.getMotDePasse() == null) {
            erreurs.rejectValue("motDePasse", "obligatoire", "Choisissez un premier mot de passe");
        }
        if (erreurs.hasErrors()) {
            return "admin/etudiant-form";
        }
        try {
            compteService.inscrireEtudiant(form.versEtudiant(), form.getMotDePasse());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "admin/etudiant-form";
        }
        redirection.addFlashAttribute("succes", "Étudiant ajouté");
        return "redirect:/admin/etudiants";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("form", EtudiantForm.depuis(etudiantService.trouver(id)));
        model.addAttribute("id", id);
        return "admin/etudiant-form";
    }

    @PostMapping("/{id}/modifier")
    public String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("form") EtudiantForm form,
            BindingResult erreurs, Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (erreurs.hasErrors()) {
            return "admin/etudiant-form";
        }
        try {
            compteService.modifierEtudiant(id, form.versEtudiant(), form.getMotDePasse());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return "admin/etudiant-form";
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées");
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/encadrant")
    public String affecterEncadrant(@PathVariable Long id, @RequestParam Long enseignantId,
            RedirectAttributes redirection) {
        Etudiant etudiant = etudiantService.affecterEncadrant(id, enseignantId);
        redirection.addFlashAttribute("succes", etudiant.getEncadrant().getNomComplet()
                + " encadre maintenant " + etudiant.getNomComplet());
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            compteService.supprimerEtudiant(id);
            redirection.addFlashAttribute("succes", "Étudiant supprimé");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/etudiants";
    }
}
