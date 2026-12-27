package tn.iit.stages.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;

@Service
@Transactional
public class SuiviService {

    private final StageService stageService;
    private final EtapeRepository etapes;
    private final ReunionRepository reunions;
    private final ObservationRepository observations;
    private final LivrableRepository livrables;

    public SuiviService(StageService stageService, EtapeRepository etapes, ReunionRepository reunions,
                        ObservationRepository observations, LivrableRepository livrables) {
        this.stageService = stageService;
        this.etapes = etapes;
        this.reunions = reunions;
        this.observations = observations;
        this.livrables = livrables;
    }

    // ----- Étapes -----

    @Transactional(readOnly = true)
    public List<Etape> listerEtapes(Long stageId) {
        return etapes.findByStageIdOrderByOrdre(stageId);
    }

    public Etape ajouterEtape(Long stageId, Etape etape) {
        Stage stage = stageService.trouver(stageId);
        verifierOuvert(stage);
        // Sinon le stage serait prêt à soutenir avec une étape non validée
        if (stage.getStatut() == StatutStage.PRET_SOUTENANCE
                || stage.getStatut() == StatutStage.SOUTENANCE_PLANIFIEE) {
            throw new RegleMetierException("Le stage attend sa soutenance : on n'ajoute plus d'étape");
        }
        etape.setStage(stage);
        return etapes.save(etape);
    }

    public Etape modifierEtape(Long id, String titre, String description, LocalDate dateLimite) {
        Etape etape = etapeModifiable(id);
        etape.setTitre(titre);
        etape.setDescription(description);
        etape.setDateLimite(dateLimite);
        return etape;
    }

    public void supprimerEtape(Long id) {
        etapes.delete(etapeModifiable(id));
    }

    // L'étudiant déclare son avancement : le statut de l'étape suit le pourcentage
    public Etape declarerAvancement(Long etapeId, int pourcentage) {
        if (pourcentage < 0 || pourcentage > 100) {
            throw new RegleMetierException("L'avancement doit être entre 0 et 100");
        }
        Etape etape = trouverEtape(etapeId);
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new RegleMetierException("Cette étape est déjà validée");
        }
        Stage stage = etape.getStage();
        if (!stage.getStatut().accepteAvancement()) {
            throw new RegleMetierException("L'avancement se déclare seulement pendant le stage");
        }
        // La première déclaration fait passer le stage de « démarré » à « en cours »
        stage.setStatut(StatutStage.EN_COURS);
        etape.setAvancement(pourcentage);
        if (pourcentage == 0) {
            etape.setStatut(StatutEtape.A_FAIRE);
        } else if (pourcentage < 100) {
            etape.setStatut(StatutEtape.EN_COURS);
        } else {
            etape.setStatut(StatutEtape.TERMINEE);
        }
        return etape;
    }

    // L'encadrant valide seulement une étape terminée
    public Etape validerEtape(Long etapeId) {
        Etape etape = trouverEtape(etapeId);
        verifierOuvert(etape.getStage());
        if (etape.getStatut() != StatutEtape.TERMINEE) {
            throw new RegleMetierException("Seule une étape terminée peut être validée");
        }
        etape.setStatut(StatutEtape.VALIDEE);
        etape.setDateValidation(LocalDate.now());
        return etape;
    }

    private void verifierOuvert(Stage stage) {
        if (stage.getStatut().estClos()) {
            throw new RegleMetierException("Ce stage est clos : ses étapes ne changent plus");
        }
    }

    // Une étape validée reste telle quelle : elle fait partie de l'historique du stage
    private Etape etapeModifiable(Long id) {
        Etape etape = trouverEtape(id);
        verifierOuvert(etape.getStage());
        if (etape.getStatut() == StatutEtape.VALIDEE) {
            throw new RegleMetierException("Une étape validée ne peut plus être modifiée ni supprimée");
        }
        return etape;
    }

    private Etape trouverEtape(Long id) {
        return etapes.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étape introuvable : " + id));
    }

    // ----- Réunions -----

    @Transactional(readOnly = true)
    public List<Reunion> listerReunions(Long stageId) {
        return reunions.findByStageIdOrderByDateHeure(stageId);
    }

    public Reunion ajouterReunion(Long stageId, Reunion reunion) {
        reunion.setStage(stageService.trouver(stageId));
        return reunions.save(reunion);
    }

    public Reunion modifierReunion(Long id, Reunion donnees) {
        Reunion reunion = trouverReunion(id);
        reunion.setDateHeure(donnees.getDateHeure());
        reunion.setLieu(donnees.getLieu());
        reunion.setOrdreDuJour(donnees.getOrdreDuJour());
        reunion.setCompteRendu(donnees.getCompteRendu());
        return reunion;
    }

    public void supprimerReunion(Long id) {
        reunions.delete(trouverReunion(id));
    }

    private Reunion trouverReunion(Long id) {
        return reunions.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Réunion introuvable : " + id));
    }

    // ----- Observations -----

    @Transactional(readOnly = true)
    public List<Observation> listerObservations(Long stageId) {
        return observations.findByStageIdOrderByDateCreationDesc(stageId);
    }

    public Observation ajouterObservation(Long stageId, Observation observation) {
        observation.setStage(stageService.trouver(stageId));
        return observations.save(observation);
    }

    // ----- Livrables -----

    @Transactional(readOnly = true)
    public List<Livrable> listerLivrables(Long stageId) {
        return livrables.findByStageIdOrderByDateDepotDesc(stageId);
    }

    public Livrable deposerLivrable(Long stageId, Livrable livrable) {
        livrable.setStage(stageService.trouver(stageId));
        return livrables.save(livrable);
    }
}