package tn.iit.stages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutDemande;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

@DataJpaTest
@ActiveProfiles("test")
@Import({EntrepriseService.class, EnseignantService.class, EtudiantService.class,
        StageService.class, SuiviService.class, DemandeService.class})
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
    @Autowired
    private DemandeService demandeService;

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
        stageService.changerStatut(stage.getId(), StatutStage.DEMARRE);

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

    @Test
    void uneEtapeSeModifieEtSeSupprimeTantQuElleNEstPasValidee() {
        Etape etape = suiviService.ajouterEtape(stage.getId(), new Etape("Analyse", 1, null));
        suiviService.modifierEtape(etape.getId(), "Conception", "Diagrammes", null);
        assertThat(etape.getTitre()).isEqualTo("Conception");

        stageService.changerStatut(stage.getId(), StatutStage.DEMARRE);
        suiviService.declarerAvancement(etape.getId(), 100);
        suiviService.validerEtape(etape.getId());
        assertThatThrownBy(() -> suiviService.supprimerEtape(etape.getId()))
                .isInstanceOf(RegleMetierException.class);

        Etape autre = suiviService.ajouterEtape(stage.getId(), new Etape("Tests", 2, null));
        suiviService.supprimerEtape(autre.getId());
        assertThat(suiviService.listerEtapes(stage.getId())).containsExactly(etape);
    }

    // ----- Cycle de vie -----

    @Test
    void unStageSuitLOrdreDesEtats() {
        Long id = stage.getId();
        assertThat(stage.getStatut()).isEqualTo(StatutStage.AFFECTE);
        assertThatThrownBy(() -> stageService.changerStatut(id, StatutStage.SOUTENU))
                .isInstanceOf(RegleMetierException.class);

        stageService.changerStatut(id, StatutStage.DEMARRE);
        stageService.changerStatut(id, StatutStage.EN_COURS);
        validerUneEtape();
        stageService.changerStatut(id, StatutStage.PRET_SOUTENANCE);
        assertThatThrownBy(() -> stageService.changerStatut(id, StatutStage.SOUTENANCE_PLANIFIEE))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> stageService.planifierSoutenance(id, null))
                .isInstanceOf(RegleMetierException.class);
        // Dates calculées pour que le test reste valable les années suivantes
        LocalDate fin = stage.getDateFin().isAfter(LocalDate.now()) ? stage.getDateFin() : LocalDate.now();
        LocalDateTime date = fin.plusDays(12).atTime(9, 0);
        assertThatThrownBy(() -> stageService.planifierSoutenance(id, stage.getDateFin().minusDays(1).atTime(9, 0)))
                .isInstanceOf(RegleMetierException.class);
        stageService.planifierSoutenance(id, date.minusDays(2));
        stageService.planifierSoutenance(id, date);
        // Impossible de marquer « soutenu » avant la date
        assertThatThrownBy(() -> stageService.changerStatut(id, StatutStage.SOUTENU))
                .isInstanceOf(RegleMetierException.class);
        LocalDateTime passee = LocalDateTime.now().minusHours(1);
        stage.setDateSoutenance(passee);
        stageService.changerStatut(id, StatutStage.SOUTENU);

        assertThat(stage.getStatut()).isEqualTo(StatutStage.SOUTENU);
        assertThat(stage.getDateSoutenance()).isEqualTo(passee);
        assertThatThrownBy(() -> suiviService.ajouterEtape(id, new Etape("Trop tard", 1, null)))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> stageService.changerStatut(id, StatutStage.ANNULE))
                .isInstanceOf(RegleMetierException.class);
    }

    private void validerUneEtape() {
        Etape etape = suiviService.ajouterEtape(stage.getId(), new Etape("Rapport", 1, null));
        suiviService.declarerAvancement(etape.getId(), 100);
        suiviService.validerEtape(etape.getId());
    }

    @Test
    void pretASoutenirExigeToutesLesEtapesValidees() {
        Long id = stage.getId();
        stageService.changerStatut(id, StatutStage.DEMARRE);
        stageService.changerStatut(id, StatutStage.EN_COURS);
        assertThatThrownBy(() -> stageService.changerStatut(id, StatutStage.PRET_SOUTENANCE))
                .isInstanceOf(RegleMetierException.class);

        validerUneEtape();
        Etape restante = suiviService.ajouterEtape(id, new Etape("Tests", 2, null));
        assertThatThrownBy(() -> stageService.changerStatut(id, StatutStage.PRET_SOUTENANCE))
                .isInstanceOf(RegleMetierException.class);

        suiviService.declarerAvancement(restante.getId(), 100);
        suiviService.validerEtape(restante.getId());
        stageService.changerStatut(id, StatutStage.PRET_SOUTENANCE);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.PRET_SOUTENANCE);
    }

    @Test
    void onNAjoutePlusDEtapeQuandLeStageAttendSaSoutenance() {
        Long id = stage.getId();
        stageService.changerStatut(id, StatutStage.DEMARRE);
        stageService.changerStatut(id, StatutStage.EN_COURS);
        validerUneEtape();
        stageService.changerStatut(id, StatutStage.PRET_SOUTENANCE);
        assertThatThrownBy(() -> suiviService.ajouterEtape(id, new Etape("Trop tard", 2, null)))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void lAvancementSeDeclareSeulementPendantLeStage() {
        Etape etape = suiviService.ajouterEtape(stage.getId(), new Etape("Analyse", 1, null));
        assertThatThrownBy(() -> suiviService.declarerAvancement(etape.getId(), 20))
                .isInstanceOf(RegleMetierException.class);

        stageService.changerStatut(stage.getId(), StatutStage.DEMARRE);
        suiviService.declarerAvancement(etape.getId(), 20);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_COURS);

        suiviService.declarerAvancement(etape.getId(), 100);
        suiviService.validerEtape(etape.getId());
        stageService.changerStatut(stage.getId(), StatutStage.PRET_SOUTENANCE);
        assertThatThrownBy(() -> suiviService.declarerAvancement(etape.getId(), 30))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unStageAnnuleGardeSonEncadrantQuandIlEstReactive() {
        stageService.changerStatut(stage.getId(), StatutStage.ANNULE);
        stageService.changerStatut(stage.getId(), StatutStage.INITIAL);

        assertThat(stage.getStatut()).isEqualTo(StatutStage.AFFECTE);
        assertThat(etudiant.getEncadrant()).isEqualTo(enseignant);
    }

    // ----- Demandes d'encadrement -----

    private Etudiant omarAvecUnStage() {
        Etudiant omar = etudiantService.creer(
                new Etudiant("E002", "Gharbi", "Omar", "omar@exemple.tn", "Informatique"));
        stageService.creer(nouveauStage(), omar.getId(), entreprise.getId());
        return omar;
    }

    @Test
    void lePremierEnseignantQuiAccepteDevientLEncadrant() {
        Etudiant omar = omarAvecUnStage();
        Stage sonStage = stageService.trouverParEtudiant(omar.getId());
        Enseignant ines = enseignantService.creer(new Enseignant("Mejri", "Ines", "ines@exemple.tn", null));
        DemandeEncadrement aSami = demandeService.envoyer(omar.getId(), enseignant.getId(), "Bonjour");
        DemandeEncadrement aInes = demandeService.envoyer(omar.getId(), ines.getId(), null);
        assertThat(sonStage.getStatut()).isEqualTo(StatutStage.INITIAL);
        assertThatThrownBy(() -> demandeService.envoyer(omar.getId(), ines.getId(), null))
                .isInstanceOf(RegleMetierException.class);

        // Un enseignant ne répond pas à la demande d'un autre
        assertThatThrownBy(() -> demandeService.accepter(aSami.getId(), ines.getId()))
                .isInstanceOf(RessourceIntrouvableException.class);
        demandeService.accepter(aInes.getId(), ines.getId());

        assertThat(omar.getEncadrant()).isEqualTo(ines);
        assertThat(sonStage.getStatut()).isEqualTo(StatutStage.AFFECTE);
        assertThat(aInes.getStatut()).isEqualTo(StatutDemande.ACCEPTEE);
        assertThat(aSami.getStatut()).isEqualTo(StatutDemande.ANNULEE);
        assertThatThrownBy(() -> demandeService.accepter(aSami.getId(), enseignant.getId()))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> demandeService.envoyer(omar.getId(), enseignant.getId(), null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void unRefusLaisseLeStageInitial() {
        Etudiant omar = omarAvecUnStage();
        DemandeEncadrement demande = demandeService.envoyer(omar.getId(), enseignant.getId(), null);

        demandeService.refuser(demande.getId(), enseignant.getId(), "Trop d'étudiants cette année");

        assertThat(demande.getStatut()).isEqualTo(StatutDemande.REFUSEE);
        assertThat(omar.getEncadrant()).isNull();
        assertThat(stageService.trouverParEtudiant(omar.getId()).getStatut()).isEqualTo(StatutStage.INITIAL);
        // Il peut demander à nouveau
        assertThat(demandeService.envoyer(omar.getId(), enseignant.getId(), null).getId()).isNotNull();
    }

    @Test
    void unRejetRameneLeStageALEtatInitial() {
        Etudiant omar = omarAvecUnStage();
        Stage sonStage = stageService.trouverParEtudiant(omar.getId());
        DemandeEncadrement demande = demandeService.envoyer(omar.getId(), enseignant.getId(), null);
        demandeService.accepter(demande.getId(), enseignant.getId());

        demandeService.rejeterAffectation(sonStage.getId(), "Sujet trop éloigné");

        assertThat(sonStage.getStatut()).isEqualTo(StatutStage.INITIAL);
        assertThat(omar.getEncadrant()).isNull();
        assertThat(demande.getStatut()).isEqualTo(StatutDemande.REFUSEE);
        assertThat(demande.getMotif()).isEqualTo("Sujet trop éloigné");

        stageService.changerStatut(stage.getId(), StatutStage.DEMARRE);
        assertThatThrownBy(() -> demandeService.rejeterAffectation(stage.getId(), null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void supprimerUnePersonneSupprimeSesDemandes() {
        Etudiant omar = etudiantService.creer(
                new Etudiant("E002", "Gharbi", "Omar", "omar@exemple.tn", "Informatique"));
        Enseignant ines = enseignantService.creer(new Enseignant("Mejri", "Ines", "ines@exemple.tn", null));
        demandeService.envoyer(omar.getId(), ines.getId(), null);
        demandeService.envoyer(omar.getId(), enseignant.getId(), null);

        enseignantService.supprimer(ines.getId());
        assertThat(demandeService.listerParEtudiant(omar.getId())).hasSize(1);
        etudiantService.supprimer(omar.getId());
        assertThat(demandeService.listerParEnseignant(enseignant.getId())).isEmpty();
    }
}
