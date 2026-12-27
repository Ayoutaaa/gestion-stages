package tn.iit.stages.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EtapeRepository;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.StagesParEntreprise;

@Service
@Transactional
public class StageService {

    private final StageRepository stages;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;
    private final EtapeRepository etapes;

    public StageService(StageRepository stages, EtudiantService etudiantService,
                        EntrepriseService entrepriseService, EtapeRepository etapes) {
        this.stages = stages;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
        this.etapes = etapes;
    }

    @Transactional(readOnly = true)
    public List<Stage> lister() {
        return stages.findAll();
    }

    @Transactional(readOnly = true)
    public List<Stage> listerParEncadrant(Long enseignantId) {
        return stages.findByEncadrant(enseignantId);
    }

    @Transactional(readOnly = true)
    public List<Stage> listerParEtudiants(Collection<Long> etudiantIds) {
        return stages.findByEtudiantIdIn(etudiantIds);
    }

    @Transactional(readOnly = true)
    public Stage trouver(Long id) {
        return stages.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable : " + id));
    }

    @Transactional(readOnly = true)
    public Stage trouverParEtudiant(Long etudiantId) {
        return stages.findByEtudiantId(etudiantId)
                .orElseThrow(() -> new RessourceIntrouvableException("Cet étudiant n'a pas de stage"));
    }

    public Stage creer(Stage stage, Long etudiantId, Long entrepriseId) {
        verifierDates(stage.getDateDebut(), stage.getDateFin());
        if (stages.existsByEtudiantId(etudiantId)) {
            throw new RegleMetierException("Cet étudiant a déjà un stage");
        }
        stage.setEtudiant(etudiantService.trouver(etudiantId));
        stage.setEntreprise(entrepriseService.trouver(entrepriseId));
        stage.setStatut(statutDeDepart(stage));
        return stages.save(stage);
    }

    public Stage modifier(Long id, Stage donnees, Long entrepriseId) {
        verifierDates(donnees.getDateDebut(), donnees.getDateFin());
        Stage stage = trouver(id);
        stage.setSujet(donnees.getSujet());
        stage.setDescription(donnees.getDescription());
        stage.setDateDebut(donnees.getDateDebut());
        stage.setDateFin(donnees.getDateFin());
        stage.setEntreprise(entrepriseService.trouver(entrepriseId));
        return stage;
    }

    public Stage changerStatut(Long id, StatutStage statut) {
        Stage stage = trouver(id);
        verifierPassage(stage, statut);
        if (statut == StatutStage.AFFECTE && stage.getEtudiant().getEncadrant() == null) {
            throw new RegleMetierException("Cet étudiant n'a pas encore d'encadrant");
        }
        if (statut == StatutStage.SOUTENANCE_PLANIFIEE) {
            throw new RegleMetierException("Choisissez la date de la soutenance");
        }
        if (statut == StatutStage.SOUTENU
                && (stage.getDateSoutenance() == null || stage.getDateSoutenance().isAfter(LocalDateTime.now()))) {
            throw new RegleMetierException("La soutenance n'a pas encore eu lieu");
        }
        if (statut == StatutStage.PRET_SOUTENANCE) {
            verifierEtapesValidees(id);
        }
        if (statut == StatutStage.INITIAL) {
            // Après un rejet, l'étudiant cherche un autre encadrant ; après une annulation, il garde le sien
            if (stage.getStatut() == StatutStage.AFFECTE) {
                stage.getEtudiant().setEncadrant(null);
            }
            stage.setDateSoutenance(null);
            stage.setStatut(statutDeDepart(stage));
            return stage;
        }
        stage.setStatut(statut);
        return stage;
    }

    // La date d'une soutenance déjà planifiée peut encore changer
    public Stage planifierSoutenance(Long id, LocalDateTime date) {
        Stage stage = trouver(id);
        if (stage.getStatut() != StatutStage.SOUTENANCE_PLANIFIEE) {
            verifierPassage(stage, StatutStage.SOUTENANCE_PLANIFIEE);
        }
        if (date == null) {
            throw new RegleMetierException("Choisissez la date de la soutenance");
        }
        if (date.toLocalDate().isBefore(stage.getDateFin())) {
            throw new RegleMetierException("La soutenance ne peut pas être avant la fin du stage");
        }
        if (date.isBefore(LocalDateTime.now())) {
            throw new RegleMetierException("La soutenance ne peut pas être dans le passé");
        }
        stage.setDateSoutenance(date);
        stage.setStatut(StatutStage.SOUTENANCE_PLANIFIEE);
        return stage;
    }

    public void supprimer(Long id) {
        stages.delete(trouver(id));
    }

    // Statistiques de l'administrateur
    @Transactional(readOnly = true)
    public long compterParStatut(StatutStage statut) {
        return stages.countByStatut(statut);
    }

    @Transactional(readOnly = true)
    public List<StagesParEntreprise> compterParEntreprise() {
        return stages.compterParEntreprise();
    }

    private StatutStage statutDeDepart(Stage stage) {
        return stage.getEtudiant().getEncadrant() == null ? StatutStage.INITIAL : StatutStage.AFFECTE;
    }

    private void verifierPassage(Stage stage, StatutStage statut) {
        if (!stage.getStatut().peutPasserA(statut)) {
            throw new RegleMetierException("Ce changement ne respecte pas l'ordre des états du stage");
        }
    }

    // Prêt à soutenir : le stage a des étapes et l'encadrant les a toutes validées
    private void verifierEtapesValidees(Long stageId) {
        List<Etape> suivies = etapes.findByStageIdOrderByOrdre(stageId);
        if (suivies.isEmpty()
                || suivies.stream().anyMatch(etape -> etape.getStatut() != StatutEtape.VALIDEE)) {
            throw new RegleMetierException("Toutes les étapes doivent être validées avant la soutenance");
        }
    }

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new RegleMetierException("La date de fin doit être après la date de début");
        }
    }
}