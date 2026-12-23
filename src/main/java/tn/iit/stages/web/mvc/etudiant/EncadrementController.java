package tn.iit.stages.web.mvc.etudiant;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.web.mvc.form.DemandeForm;

/** L'étudiant cherche son encadrant. La page s'ouvre même s'il n'a pas encore de stage. */
@Controller
@RequestMapping("/etudiant/encadrement")
public class EncadrementController {

    private final DemandeService demandeService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public EncadrementController(DemandeService demandeService, EtudiantService etudiantService,
            EnseignantService enseignantService) {
        this.demandeService = demandeService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String afficher(@AuthenticationPrincipal Utilisateur moi, Model model) {
        model.addAttribute("demandeForm", new DemandeForm());
        return page(moi, model);
    }

    @PostMapping
    public String envoyer(@AuthenticationPrincipal Utilisateur moi,
            @Valid @ModelAttribute("demandeForm") DemandeForm form, BindingResult erreurs, Model model,
            RedirectAttributes redirection) {
        if (erreurs.hasErrors()) {
            return page(moi, model);
        }
        try {
            DemandeEncadrement demande = demandeService.envoyer(
                    moi.getPersonneId(), form.getEnseignantId(), form.getMessage());
            redirection.addFlashAttribute("succes", "Demande envoyée à " + demande.getEnseignant().getNomComplet());
        } catch (RegleMetierException e) {
            erreurs.reject("metier", e.getMessage());
            return page(moi, model);
        }
        return "redirect:/etudiant/encadrement";
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi,
            RedirectAttributes redirection) {
        try {
            demandeService.annuler(id, moi.getPersonneId());
            redirection.addFlashAttribute("succes", "Demande annulée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/etudiant/encadrement";
    }

    private String page(Utilisateur moi, Model model) {
        model.addAttribute("encadrant", etudiantService.trouver(moi.getPersonneId()).getEncadrant());
        model.addAttribute("demandes", demandeService.listerParEtudiant(moi.getPersonneId()));
        model.addAttribute("enseignants", enseignantService.lister());
        return "etudiant/encadrement";
    }
}
