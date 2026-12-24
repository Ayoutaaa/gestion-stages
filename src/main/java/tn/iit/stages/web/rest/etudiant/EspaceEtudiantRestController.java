package tn.iit.stages.web.rest.etudiant;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.DemandeEnvoyeeDto;
import tn.iit.stages.dto.EncadrementDto;
import tn.iit.stages.dto.EnseignantDto;
import tn.iit.stages.dto.EtapeDto;
import tn.iit.stages.dto.LivrableDto;
import tn.iit.stages.dto.StageDetailDto;
import tn.iit.stages.dto.saisie.AvancementSaisie;
import tn.iit.stages.dto.saisie.DemandeSaisie;
import tn.iit.stages.dto.saisie.LivrableSaisie;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.rest.FicheStage;

/** L'étudiant vient toujours de la session, jamais de l'adresse : il ne peut agir que sur son propre stage. */
@RestController
@RequestMapping("/api/etudiant")
public class EspaceEtudiantRestController {

    private final StageService stageService;
    private final SuiviService suiviService;
    private final DemandeService demandeService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final FicheStage fiche;

    public EspaceEtudiantRestController(StageService stageService, SuiviService suiviService,
            DemandeService demandeService, EtudiantService etudiantService, EnseignantService enseignantService,
            FicheStage fiche) {
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.demandeService = demandeService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.fiche = fiche;
    }

    // ----- Le stage -----

    // 204 si l'étudiant n'a pas encore de stage : ce n'est pas une erreur, Angular l'invite à chercher un encadrant
    @GetMapping("/stage")
    public ResponseEntity<StageDetailDto> monStage(@AuthenticationPrincipal Utilisateur moi) {
        try {
            return ResponseEntity.ok(fiche.complete(stageDe(moi)));
        } catch (RessourceIntrouvableException e) {
            return ResponseEntity.noContent().build();
        }
    }

    @PutMapping("/etapes/{etapeId}/avancement")
    public EtapeDto declarerAvancement(@PathVariable Long etapeId, @Valid @RequestBody AvancementSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        if (suiviService.listerEtapes(stageDe(moi).getId()).stream()
                .noneMatch(etape -> etape.getId().equals(etapeId))) {
            throw new RessourceIntrouvableException("Étape introuvable : " + etapeId);
        }
        return EtapeDto.de(suiviService.declarerAvancement(etapeId, saisie.pourcentage()));
    }

    @PostMapping("/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDto deposer(@Valid @RequestBody LivrableSaisie saisie, @AuthenticationPrincipal Utilisateur moi) {
        return LivrableDto.de(suiviService.deposerLivrable(stageDe(moi).getId(), saisie.versLivrable()));
    }

    // ----- L'encadrement -----

    @GetMapping("/encadrement")
    public EncadrementDto encadrement(@AuthenticationPrincipal Utilisateur moi) {
        Enseignant encadrant = etudiantService.trouver(moi.getPersonneId()).getEncadrant();
        List<EncadrementDto.Choix> enseignants = enseignantService.lister().stream()
                .map(enseignant -> new EncadrementDto.Choix(enseignant.getId(), enseignant.getNomComplet(),
                        enseignant.getSpecialite()))
                .toList();
        return new EncadrementDto(encadrant == null ? null : EnseignantDto.de(encadrant),
                demandeService.listerParEtudiant(moi.getPersonneId()).stream().map(DemandeEnvoyeeDto::de).toList(),
                enseignants);
    }

    @PostMapping("/demandes")
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeEnvoyeeDto envoyerDemande(@Valid @RequestBody DemandeSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        return DemandeEnvoyeeDto.de(
                demandeService.envoyer(moi.getPersonneId(), saisie.enseignantId(), saisie.message()));
    }

    // La demande reste visible avec le statut « annulée » : ce n'est donc pas un DELETE
    @PostMapping("/demandes/{id}/annuler")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annulerDemande(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi) {
        demandeService.annuler(id, moi.getPersonneId());
    }

    private Stage stageDe(Utilisateur moi) {
        return stageService.trouverParEtudiant(moi.getPersonneId());
    }
}
