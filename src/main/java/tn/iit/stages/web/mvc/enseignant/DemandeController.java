package tn.iit.stages.web.mvc.enseignant;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutDemande;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.StageService;

/** L'enseignant voit toutes les demandes reçues, puis accepte ou refuse chacune. */
@Controller
@RequestMapping("/enseignant/demandes")
public class DemandeController {

    private final DemandeService demandeService;
    private final StageService stageService;

    public DemandeController(DemandeService demandeService, StageService stageService) {
        this.demandeService = demandeService;
        this.stageService = stageService;
    }

    @GetMapping
    public String lister(@AuthenticationPrincipal Utilisateur moi, Model model) {
        List<DemandeEncadrement> demandes = demandeService.listerParEnseignant(moi.getPersonneId());
        // La plus ancienne d'abord : c'est l'étudiant qui attend depuis le plus longtemps
        List<DemandeEncadrement> enAttente = demandes.reversed().stream()
                .filter(demande -> demande.getStatut() == StatutDemande.EN_ATTENTE).toList();
        Map<Long, Stage> stages = stageService.listerParEtudiants(
                        enAttente.stream().map(demande -> demande.getEtudiant().getId()).toList()).stream()
                .collect(Collectors.toMap(stage -> stage.getEtudiant().getId(), Function.identity()));
        model.addAttribute("enAttente", enAttente);
        model.addAttribute("traitees", demandes.stream()
                .filter(demande -> demande.getStatut() != StatutDemande.EN_ATTENTE).toList());
        model.addAttribute("stages", stages);
        return "enseignant/demandes";
    }

    @PostMapping("/{id}/accepter")
    public String accepter(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi,
            RedirectAttributes redirection) {
        try {
            Etudiant etudiant = demandeService.accepter(id, moi.getPersonneId());
            redirection.addFlashAttribute("succes", "Vous encadrez maintenant " + etudiant.getNomComplet());
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/demandes";
    }

    @PostMapping("/{id}/refuser")
    public String refuser(@PathVariable Long id, @RequestParam(required = false) String motif,
            @AuthenticationPrincipal Utilisateur moi, RedirectAttributes redirection) {
        try {
            demandeService.refuser(id, moi.getPersonneId(), motif);
            redirection.addFlashAttribute("succes", "Demande refusée");
        } catch (RegleMetierException e) {
            redirection.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/enseignant/demandes";
    }
}
