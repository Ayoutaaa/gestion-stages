package tn.iit.stages.web.rest.enseignant;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.EspaceEnseignantDto;
import tn.iit.stages.dto.EtapeDto;
import tn.iit.stages.dto.ObservationDto;
import tn.iit.stages.dto.PersonneDto;
import tn.iit.stages.dto.RendezVousDto;
import tn.iit.stages.dto.ReunionDto;
import tn.iit.stages.dto.StageDetailDto;
import tn.iit.stages.dto.saisie.EtapeSaisie;
import tn.iit.stages.dto.saisie.MotifSaisie;
import tn.iit.stages.dto.saisie.ObservationSaisie;
import tn.iit.stages.dto.saisie.ReunionSaisie;
import tn.iit.stages.dto.saisie.SoutenanceSaisie;
import tn.iit.stages.dto.saisie.StatutSaisie;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.rest.FicheStage;

@RestController
@RequestMapping("/api/enseignant")
public class EspaceEnseignantRestController {

    // Annuler ou réactiver un stage reste réservé à l'administrateur
    private static final Set<StatutStage> STATUTS_PERMIS = Set.of(
            StatutStage.DEMARRE, StatutStage.EN_COURS, StatutStage.PRET_SOUTENANCE, StatutStage.SOUTENU);

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final SuiviService suiviService;
    private final DemandeService demandeService;
    private final FicheStage fiche;

    public EspaceEnseignantRestController(EtudiantService etudiantService, StageService stageService,
            SuiviService suiviService, DemandeService demandeService, FicheStage fiche) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.demandeService = demandeService;
        this.fiche = fiche;
    }

    // ----- Consulter -----

    @GetMapping
    public EspaceEnseignantDto accueil(@AuthenticationPrincipal Utilisateur moi) {
        List<Stage> stages = stageService.listerParEncadrant(moi.getPersonneId());
        Set<Long> enStage = stages.stream().map(stage -> stage.getEtudiant().getId()).collect(Collectors.toSet());
        LocalDateTime maintenant = LocalDateTime.now();
        return new EspaceEnseignantDto(
                stages.stream().map(stage -> fiche.resume(stage, moi.getNomComplet())).toList(),
                etudiantService.listerParEncadrant(moi.getPersonneId()).stream()
                        .filter(etudiant -> !enStage.contains(etudiant.getId())).map(PersonneDto::de).toList(),
                demandeService.compterEnAttente(moi.getPersonneId()),
                agenda(stages).stream()
                        .filter(rendezVous -> rendezVous.reunion().dateHeure().isAfter(maintenant)).limit(4).toList());
    }

    @GetMapping("/reunions")
    public List<RendezVousDto> reunions(@AuthenticationPrincipal Utilisateur moi) {
        return agenda(stageService.listerParEncadrant(moi.getPersonneId()));
    }

    @GetMapping("/stages/{id}")
    public StageDetailDto stage(@PathVariable Long id, @AuthenticationPrincipal Utilisateur moi) {
        return fiche.complete(monStage(id, moi));
    }

    // ----- Cycle de vie du stage -----

    @PutMapping("/stages/{id}/statut")
    public StageDetailDto changerStatut(@PathVariable Long id, @Valid @RequestBody StatutSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        monStage(id, moi);
        if (!STATUTS_PERMIS.contains(saisie.statut())) {
            throw new RegleMetierException("Ce changement est réservé à l'administrateur");
        }
        stageService.changerStatut(id, saisie.statut());
        return stage(id, moi);
    }

    @PutMapping("/stages/{id}/soutenance")
    public StageDetailDto planifierSoutenance(@PathVariable Long id, @Valid @RequestBody SoutenanceSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        monStage(id, moi);
        stageService.planifierSoutenance(id, saisie.date());
        return stage(id, moi);
    }

    // Après un rejet, l'enseignant n'a plus accès à la fiche : la réponse est vide
    @PostMapping("/stages/{id}/rejeter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rejeter(@PathVariable Long id, @Valid @RequestBody MotifSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        monStage(id, moi);
        demandeService.rejeterAffectation(id, saisie.motif());
    }

    // ----- Étapes et observations -----

    @PostMapping("/stages/{id}/etapes")
    @ResponseStatus(HttpStatus.CREATED)
    public EtapeDto ajouterEtape(@PathVariable Long id, @Valid @RequestBody EtapeSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        monStage(id, moi);
        int ordre = suiviService.listerEtapes(id).stream().mapToInt(Etape::getOrdre).max().orElse(0) + 1;
        return EtapeDto.de(suiviService.ajouterEtape(id, saisie.versEtape(ordre)));
    }

    @PostMapping("/stages/{id}/etapes/{etapeId}/valider")
    public EtapeDto validerEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @AuthenticationPrincipal Utilisateur moi) {
        verifierEtape(id, etapeId, moi);
        return EtapeDto.de(suiviService.validerEtape(etapeId));
    }

    @PutMapping("/stages/{id}/etapes/{etapeId}")
    public EtapeDto modifierEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @Valid @RequestBody EtapeSaisie saisie, @AuthenticationPrincipal Utilisateur moi) {
        verifierEtape(id, etapeId, moi);
        return EtapeDto.de(suiviService.modifierEtape(etapeId, saisie.titre(), saisie.description(),
                saisie.dateLimite()));
    }

    @DeleteMapping("/stages/{id}/etapes/{etapeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerEtape(@PathVariable Long id, @PathVariable Long etapeId,
            @AuthenticationPrincipal Utilisateur moi) {
        verifierEtape(id, etapeId, moi);
        suiviService.supprimerEtape(etapeId);
    }

    @PostMapping("/stages/{id}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDto ajouterObservation(@PathVariable Long id, @Valid @RequestBody ObservationSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        monStage(id, moi);
        return ObservationDto.de(suiviService.ajouterObservation(id,
                new Observation(saisie.type(), saisie.contenu())));
    }

    // ----- Réunions -----

    @PostMapping("/stages/{id}/reunions")
    @ResponseStatus(HttpStatus.CREATED)
    public ReunionDto ajouterReunion(@PathVariable Long id, @Valid @RequestBody ReunionSaisie saisie,
            @AuthenticationPrincipal Utilisateur moi) {
        monStage(id, moi);
        return ReunionDto.de(suiviService.ajouterReunion(id, saisie.versReunion()));
    }

    @PutMapping("/stages/{id}/reunions/{reunionId}")
    public ReunionDto modifierReunion(@PathVariable Long id, @PathVariable Long reunionId,
            @Valid @RequestBody ReunionSaisie saisie, @AuthenticationPrincipal Utilisateur moi) {
        verifierReunion(id, reunionId, moi);
        return ReunionDto.de(suiviService.modifierReunion(reunionId, saisie.versReunion()));
    }

    @DeleteMapping("/stages/{id}/reunions/{reunionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerReunion(@PathVariable Long id, @PathVariable Long reunionId,
            @AuthenticationPrincipal Utilisateur moi) {
        verifierReunion(id, reunionId, moi);
        suiviService.supprimerReunion(reunionId);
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

    private void verifierEtape(Long stageId, Long etapeId, Utilisateur moi) {
        monStage(stageId, moi);
        if (suiviService.listerEtapes(stageId).stream().noneMatch(etape -> etape.getId().equals(etapeId))) {
            throw new RessourceIntrouvableException("Étape introuvable : " + etapeId);
        }
    }

    private void verifierReunion(Long stageId, Long reunionId, Utilisateur moi) {
        monStage(stageId, moi);
        if (suiviService.listerReunions(stageId).stream().noneMatch(reunion -> reunion.getId().equals(reunionId))) {
            throw new RessourceIntrouvableException("Réunion introuvable : " + reunionId);
        }
    }

    private List<RendezVousDto> agenda(List<Stage> stages) {
        return stages.stream()
                .flatMap(stage -> suiviService.listerReunions(stage.getId()).stream()
                        .map(reunion -> RendezVousDto.de(reunion, stage)))
                .sorted(Comparator.comparing(rendezVous -> rendezVous.reunion().dateHeure()))
                .toList();
    }
}
