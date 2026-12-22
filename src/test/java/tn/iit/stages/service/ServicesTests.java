package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

@DataJpaTest
@ActiveProfiles("test")
@Import({EntrepriseService.class, EnseignantService.class, EtudiantService.class,
        StageService.class, SuiviService.class})
class ServicesTests {

    @Autowired
    private EntrepriseService entrepriseService;
    @Autowired
    private EnseignantService enseignantService;
    @Autowired
    private EtudiantService etudiantService;
    @Autowired
    private StageService stageService;
    @Autowired
    private SuiviService suiviService;

    private Entreprise entreprise;
    private Enseignant enseignant;
    private Etudiant etudiant;
    private Stage stage;

    @BeforeEach
    void preparerUnStage() {
        entreprise = entrepriseService.creer(new Entreprise("Exemple Tech", "Informatique", "Sfax"));
        enseignant = enseignantService.creer(
                new Enseignant("Trabelsi", "Sami", "sami@exemple.tn", "Génie logiciel"));
        etudiant = etudiantService.creer(
                new Etudiant("E001", "Ben Ali", "Lina", "lina@exemple.tn", "Informatique"));
        etudiantService.affecterEncadrant(etudiant.getId(), enseignant.getId());
        stage = stageService.creer(nouveauStage(), etudiant.getId(), entreprise.getId());
    }

    private Stage nouveauStage() {
        return new Stage("Application web", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), null, null);
    }

    @Test
    void uneEtapeEstTermineePuisValidee() {
        Etape etape = suiviService.ajouterEtape(stage.getId(), new Etape("Analyse", 1, null));

        assertThatThrownBy(() -> suiviService.validerEtape(etape.getId()))
                .isInstanceOf(RegleMetierException.class);

        suiviService.declarerAvancement(etape.getId(), 100);
        suiviService.validerEtape(etape.getId());

        assertThat(etape.getStatut()).isEqualTo(StatutEtape.VALIDEE);
        assertThat(etape.getDateValidation()).isNotNull();
        assertThatThrownBy(() -> suiviService.declarerAvancement(etape.getId(), 50))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unDeuxiemeStageEstRefuse() {
        assertThatThrownBy(() -> stageService.creer(nouveauStage(), etudiant.getId(), entreprise.getId()))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void desDatesInverseesSontRefusees() {
        Stage inverse = new Stage("Sujet", LocalDate.of(2027, 5, 31), LocalDate.of(2027, 2, 1), null, null);

        assertThatThrownBy(() -> stageService.modifier(stage.getId(), inverse, entreprise.getId()))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void onNeSupprimePasCeQuiEstUtilise() {
        assertThatThrownBy(() -> entrepriseService.supprimer(entreprise.getId()))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> enseignantService.supprimer(enseignant.getId()))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> etudiantService.supprimer(etudiant.getId()))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unEmailDejaUtiliseEstRefuse() {
        Etudiant doublon = new Etudiant("E002", "Gharbi", "Omar", "lina@exemple.tn", "Informatique");

        assertThatThrownBy(() -> etudiantService.creer(doublon)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unStageInconnuEstSignale() {
        assertThatThrownBy(() -> stageService.trouver(999L))
                .isInstanceOf(RessourceIntrouvableException.class);
    }
}
