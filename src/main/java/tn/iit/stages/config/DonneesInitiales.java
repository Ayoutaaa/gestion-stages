package tn.iit.stages.config;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.entity.TypeObservation;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;

/**
 * Au démarrage : crée le compte administrateur, puis des données d'exemple si la base est vide.
 * Pour ne pas créer les exemples, définir DONNEES_DEMO=false.
 */
@Component
@Profile("!test")
@Order(2)
public class DonneesInitiales implements CommandLineRunner {

    private static final String MOT_DE_PASSE = "stages2027";

    private final CompteService comptes;
    private final EtudiantService etudiants;
    private final EnseignantService enseignants;
    private final EntrepriseService entreprises;
    private final StageService stages;
    private final SuiviService suivi;
    private final DemandeService demandes;
    private final String emailAdmin;
    private final String motDePasseAdmin;
    private final boolean demo;

    public DonneesInitiales(CompteService comptes, EtudiantService etudiants, EnseignantService enseignants,
                            EntrepriseService entreprises, StageService stages, SuiviService suivi, DemandeService demandes,
                            @Value("${ADMIN_EMAIL:admin@exemple.tn}") String emailAdmin,
                            @Value("${ADMIN_PASSWORD:" + MOT_DE_PASSE + "}") String motDePasseAdmin,
                            @Value("${DONNEES_DEMO:true}") boolean demo) {
        this.comptes = comptes;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.entreprises = entreprises;
        this.stages = stages;
        this.suivi = suivi;
        this.demandes = demandes;
        this.emailAdmin = emailAdmin;
        this.motDePasseAdmin = motDePasseAdmin;
        this.demo = demo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        comptes.creerAdministrateur(emailAdmin, motDePasseAdmin);
        boolean baseVide = etudiants.lister().isEmpty() && enseignants.lister().isEmpty()
                && entreprises.lister().isEmpty();
        if (demo && baseVide) {
            creerExemples();
        }
    }

    private void creerExemples() {
        Enseignant sami = enseignant("Trabelsi", "Sami", "Génie logiciel");
        Enseignant ines = enseignant("Mejri", "Ines", "Science des données");

        Entreprise olea = entreprises.creer(new Entreprise("Olea Systèmes", "Logiciel agricole", "Sfax"));
        Entreprise medina = entreprises.creer(new Entreprise("Médina Studio", "Applications mobiles", "Tunis"));
        Entreprise port = entreprises.creer(new Entreprise("Port Numérique", "Logistique", "Sousse"));

        Stage stage = stage(etudiant("E001", "Ben Ali", "Lina", "Génie logiciel", sami), olea,
                "Application de suivi des récoltes d'olives", 60, 60, StatutStage.EN_COURS, 100, 100, 70, 10, 0);
        suivi.ajouterObservation(stage.getId(), new Observation(TypeObservation.OBSERVATION,
                "Le modèle de données est clair. Les relations entre parcelles et récoltes sont bien pensées."));
        suivi.ajouterObservation(stage.getId(), new Observation(TypeObservation.RECOMMANDATION,
                "Écrire les tests des services avant de commencer les écrans."));
        suivi.ajouterReunion(stage.getId(), new Reunion(
                LocalDate.now().plusDays(3).atTime(10, 0), "Salle B12", "Démonstration du module récoltes"));
        Reunion passee = new Reunion(LocalDate.now().minusDays(18).atTime(14, 30), "Visioconférence", "Point sur l'analyse");
        passee.setCompteRendu("Analyse validée. Prochaine priorité : la saisie des récoltes.");
        suivi.ajouterReunion(stage.getId(), passee);
        suivi.deposerLivrable(stage.getId(), new Livrable("Cahier des charges", "https://example.com/cahier-des-charges"));

        Stage omar = stage(etudiant("E002", "Gharbi", "Omar", "Génie logiciel", sami), medina,
                "Refonte de l'application de réservation", 80, 40, StatutStage.EN_COURS, 100, 40, 0, 0);
        suivi.ajouterReunion(omar.getId(), new Reunion(
                LocalDate.now().plusDays(6).atTime(9, 0), "Salle B12", "Débloquer la partie réservation"));
        stage(etudiant("E003", "Jaziri", "Nour", "Science des données", ines), port,
                "Prévision des délais de livraison", 30, 90, StatutStage.EN_COURS, 100, 60, 0);
        stage(etudiant("E004", "Kallel", "Youssef", "Science des données", ines), olea,
                "Détection des maladies sur les feuilles d'olivier", 150, -10, StatutStage.SOUTENU, 100, 100, 100);
        stage(etudiant("E005", "Hamdi", "Salma", "Génie logiciel", ines), medina,
                "Parcours d'achat accessible", -20, 110, StatutStage.AFFECTE, 0, 0, 0);

        // Deux étudiants cherchent encore leur encadrant
        Etudiant mariem = etudiant("E007", "Sassi", "Mariem", "Génie logiciel", null);
        stage(mariem, port, "Suivi des conteneurs en temps réel", -30, 120, StatutStage.INITIAL);
        demandes.envoyer(mariem.getId(), sami.getId(), "Bonjour, votre cours de génie logiciel correspond à mon sujet.");
        Etudiant aziz = etudiant("E006", "Chaari", "Aziz", "Réseaux", null);
        demandes.envoyer(aziz.getId(), sami.getId(), "Bonjour, je cherche un encadrant pour un stage en réseaux.");
        demandes.envoyer(aziz.getId(), ines.getId(), null);
    }

    private Enseignant enseignant(String nom, String prenom, String specialite) {
        return comptes.inscrireEnseignant(new Enseignant(nom, prenom, email(prenom), specialite), MOT_DE_PASSE);
    }

    private Etudiant etudiant(String matricule, String nom, String prenom, String filiere, Enseignant encadrant) {
        Etudiant etudiant = comptes.inscrireEtudiant(
                new Etudiant(matricule, nom, prenom, email(prenom), filiere), MOT_DE_PASSE);
        if (encadrant != null) {
            etudiants.affecterEncadrant(etudiant.getId(), encadrant.getId());
        }
        return etudiant;
    }

    private String email(String prenom) {
        return prenom.toLowerCase() + "@exemple.tn";
    }

    // Les dates sont relatives à aujourd'hui, pour que l'exemple reste toujours d'actualité
    private Stage stage(Etudiant etudiant, Entreprise entreprise, String sujet, int joursPasses, int joursRestants,
                        StatutStage statut, int... avancements) {
        LocalDate debut = LocalDate.now().minusDays(joursPasses);
        LocalDate fin = LocalDate.now().plusDays(joursRestants);
        Stage stage = stages.creer(new Stage(sujet, debut, fin, null, null), etudiant.getId(), entreprise.getId());
        avancerJusqua(stage, statut, StatutStage.DEMARRE);
        avancerJusqua(stage, statut, StatutStage.EN_COURS);

        String[] titres = {"Analyse du besoin", "Conception", "Développement", "Tests", "Rapport final"};
        long duree = joursPasses + joursRestants;
        for (int i = 0; i < avancements.length; i++) {
            Etape etape = suivi.ajouterEtape(stage.getId(),
                    new Etape(titres[i], i + 1, debut.plusDays(duree * (i + 1) / avancements.length)));
            if (avancements[i] > 0) {
                suivi.declarerAvancement(etape.getId(), avancements[i]);
            }
            if (avancements[i] == 100 && (i == 0 || statut == StatutStage.SOUTENU)) {
                suivi.validerEtape(etape.getId());
            }
        }
        avancerJusqua(stage, statut, StatutStage.PRET_SOUTENANCE);
        if (statut == StatutStage.SOUTENU) {
            stages.planifierSoutenance(stage.getId(), fin.atTime(10, 0));
            stages.changerStatut(stage.getId(), StatutStage.SOUTENU);
        }
        return stage;
    }

    // Un stage passe par chaque état : on ne va pas plus loin que l'état voulu
    private void avancerJusqua(Stage stage, StatutStage voulu, StatutStage prochain) {
        if (prochain.compareTo(voulu) <= 0) {
            stages.changerStatut(stage.getId(), prochain);
        }
    }
}