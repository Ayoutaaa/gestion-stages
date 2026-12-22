package tn.iit.stages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.ConstraintViolationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.TypeObservation;

@DataJpaTest
@ActiveProfiles("test")
class PersistanceTests {

    @Autowired
    private TestEntityManager em;
    @Autowired
    private EnseignantRepository enseignants;
    @Autowired
    private EtudiantRepository etudiants;
    @Autowired
    private EntrepriseRepository entreprises;
    @Autowired
    private StageRepository stages;
    @Autowired
    private EtapeRepository etapes;
    @Autowired
    private ReunionRepository reunions;
    @Autowired
    private ObservationRepository observations;
    @Autowired
    private LivrableRepository livrables;

    private Enseignant encadrant;
    private Etudiant etudiant;
    private Entreprise entreprise;
    private Stage stage;

    @BeforeEach
    void preparerUnStage() {
        encadrant = enseignants.save(new Enseignant("Trabelsi", "Sami", "sami@exemple.tn", "Génie logiciel"));
        etudiant = new Etudiant("E001", "Ben Ali", "Lina", "lina@exemple.tn", "Informatique");
        etudiant.setEncadrant(encadrant);
        etudiants.save(etudiant);
        entreprise = entreprises.save(new Entreprise("Exemple Tech", "Informatique", "Sfax"));

        stage = new Stage("Application web", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31),
                etudiant, entreprise);
        stage.ajouterEtape(new Etape("Développement", 2, LocalDate.of(2027, 4, 30)));
        stage.ajouterEtape(new Etape("Analyse", 1, LocalDate.of(2027, 2, 28)));
        stage.ajouterReunion(new Reunion(LocalDateTime.of(2027, 2, 10, 10, 0), "Salle 1", "Démarrage"));
        stage.ajouterObservation(new Observation(TypeObservation.RECOMMANDATION, "Commencer par les entités"));
        stage.ajouterLivrable(new Livrable("Cahier des charges", "https://exemple.tn/cahier"));
        stages.save(stage);
        relireDepuisLaBase();
    }

    // Envoie les changements à la base et vide la mémoire, pour relire les vraies lignes
    private void relireDepuisLaBase() {
        em.flush();
        em.clear();
    }

    @Test
    void leStageEstEnregistreAvecToutSonSuivi() {
        Stage lu = stages.findByEtudiantId(etudiant.getId()).orElseThrow();

        assertThat(lu.getStatut()).isEqualTo(StatutStage.PLANIFIE);
        assertThat(lu.getEntreprise().getNom()).isEqualTo("Exemple Tech");
        assertThat(lu.getEtudiant().getEncadrant().getNomComplet()).isEqualTo("Sami Trabelsi");
        assertThat(lu.getEtapes()).extracting(Etape::getTitre).containsExactly("Analyse", "Développement");
        assertThat(lu.getReunions()).hasSize(1);
        assertThat(lu.getObservations()).hasSize(1);
        assertThat(lu.getLivrables()).hasSize(1);
    }

    @Test
    void supprimerUnStageSupprimeSonSuiviMaisPasLEtudiant() {
        stages.deleteById(stage.getId());
        relireDepuisLaBase();

        assertThat(etapes.count()).isZero();
        assertThat(reunions.count()).isZero();
        assertThat(observations.count()).isZero();
        assertThat(livrables.count()).isZero();
        assertThat(etudiants.existsById(etudiant.getId())).isTrue();
        assertThat(entreprises.existsById(entreprise.getId())).isTrue();
    }

    @Test
    void retirerUneEtapeLaSupprimeDeLaBase() {
        Stage lu = stages.findById(stage.getId()).orElseThrow();
        lu.retirerEtape(lu.getEtapes().getFirst());
        relireDepuisLaBase();

        assertThat(etapes.findByStageIdOrderByOrdre(stage.getId()))
                .extracting(Etape::getTitre).containsExactly("Développement");
    }

    @Test
    void lesEtudiantsSontRetrouvesParEncadrant() {
        Etudiant sansEncadrant = etudiants.save(
                new Etudiant("E002", "Gharbi", "Omar", "omar@exemple.tn", "Informatique"));

        assertThat(etudiants.findByEncadrantId(encadrant.getId()))
                .extracting(Etudiant::getMatricule).containsExactly("E001");
        assertThat(etudiants.findByEncadrantIsNull()).containsExactly(sansEncadrant);
        assertThat(etudiants.findByNomContainingIgnoreCase("ben")).hasSize(1);
        assertThat(etudiants.findByMatricule("E001")).isPresent();
        assertThat(etudiants.findByEmail("lina@exemple.tn")).isPresent();
        assertThat(enseignants.findById(encadrant.getId()).orElseThrow().getEtudiants()).hasSize(1);
    }

    @Test
    void lesStatistiquesComptentLesStages() {
        assertThat(stages.findByEncadrant(encadrant.getId())).hasSize(1);
        assertThat(stages.findAll()).hasSize(1);
        assertThat(stages.findByStatut(StatutStage.PLANIFIE)).hasSize(1);
        assertThat(stages.countByStatut(StatutStage.PLANIFIE)).isEqualTo(1);
        assertThat(stages.countByStatut(StatutStage.TERMINE)).isZero();
        assertThat(etapes.countByStageIdAndStatut(stage.getId(), StatutEtape.A_FAIRE)).isEqualTo(2);
        assertThat(stages.compterParEntreprise()).singleElement().satisfies(ligne -> {
            assertThat(ligne.getEntreprise()).isEqualTo("Exemple Tech");
            assertThat(ligne.getNombre()).isEqualTo(1);
        });
    }

    @Test
    void unEtudiantNePeutPasAvoirDeuxStages() {
        Stage deuxieme = new Stage("Autre sujet", LocalDate.of(2027, 6, 1), LocalDate.of(2027, 8, 31),
                etudiants.getReferenceById(etudiant.getId()), entreprises.getReferenceById(entreprise.getId()));

        assertThatThrownBy(() -> stages.saveAndFlush(deuxieme))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void unEmailInvalideEstRefuse() {
        Etudiant invalide = new Etudiant("E003", "Jaziri", "Nour", "pas-un-email", "Informatique");

        assertThatThrownBy(() -> etudiants.saveAndFlush(invalide))
                .isInstanceOf(ConstraintViolationException.class);
    }
}