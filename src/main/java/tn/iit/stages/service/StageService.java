package tn.iit.stages.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.StageRepository;
import tn.iit.stages.repository.StagesParEntreprise;

@Service
@Transactional
public class StageService {

    private final StageRepository stages;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;

    public StageService(StageRepository stages, EtudiantService etudiantService,
                        EntrepriseService entrepriseService) {
        this.stages = stages;
        this.etudiantService = etudiantService;
        this.entrepriseService = entrepriseService;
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
        stage.setStatut(statut);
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

    private void verifierDates(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null || !fin.isAfter(debut)) {
            throw new RegleMetierException("La date de fin doit être après la date de début");
        }
    }
}
