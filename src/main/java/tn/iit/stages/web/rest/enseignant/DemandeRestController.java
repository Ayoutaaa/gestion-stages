package tn.iit.stages.web.rest.enseignant;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.DemandeRecueDto;
import tn.iit.stages.dto.saisie.MotifSaisie;
import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.StageService;

/** L'enseignant voit les demandes reçues, puis accepte ou refuse chacune. */
@RestController
@RequestMapping("/api/enseignant/demandes")
public class DemandeRestController {

    private final DemandeService demandeService;
    private final StageService stageService;

    public DemandeRestController(DemandeService demandeService, StageService stageService) {
        this.demandeService = demandeService;
        this.stageService = stageService;
    }

    @GetMapping
    public List<DemandeRecueDto> lister(@AuthenticationPrincipal Utilisateur moi) {
        List<DemandeEncadrement> demandes = demandeService.listerParEnseignant(moi.getPersonneId());
        Map<Long, Stage> stages = stageService.listerParEtudiants(
                        demandes.stream().map(demande -> demande.getEtudiant().getId()).toList()).stream()
                .collect(Collectors.toMap(stage -> stage.getEtudiant().getId(), Function.identity()));
        return demandes.stream()
                .map(demande -> DemandeRecueDto.de(demande, stages.get(demande.getEtudiant().getId()))).toList();
    }

    @PostMapping("/{id}/accepter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void accepter(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi) {
        demandeService.accepter(id, moi.getPersonneId());
    }

    @PostMapping("/{id}/refuser")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void refuser(@PathVariable Long id, @Valid @RequestBody MotifSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        demandeService.refuser(id, moi.getPersonneId(), saisie.motif());
    }
}
