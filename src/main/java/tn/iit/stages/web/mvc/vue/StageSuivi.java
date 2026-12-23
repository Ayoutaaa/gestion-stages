package tn.iit.stages.web.mvc.vue;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;

/** Un stage avec son avancement comparé au temps déjà écoulé, en pourcentages, et les jours qui restent. */
public record StageSuivi(Stage stage, List<Etape> etapes, int tempsEcoule, long joursRestants) {

    // Écart toléré avant de signaler un retard
    private static final int TOLERANCE = 15;

    public static StageSuivi de(Stage stage, List<Etape> etapes, LocalDate aujourdHui) {
        long duree = ChronoUnit.DAYS.between(stage.getDateDebut(), stage.getDateFin());
        long passe = ChronoUnit.DAYS.between(stage.getDateDebut(), aujourdHui);
        int tempsEcoule = duree <= 0 ? 0 : (int) Math.clamp(passe * 100 / duree, 0, 100);
        long joursRestants = Math.max(0, ChronoUnit.DAYS.between(aujourdHui, stage.getDateFin()));
        return new StageSuivi(stage, etapes, tempsEcoule, joursRestants);
    }

    /** Le nom de l'encadrant de chaque étudiant qui en a un, d'après l'identifiant de l'étudiant. */
    public static Map<Long, String> encadrants(List<Etudiant> etudiants) {
        return etudiants.stream().filter(etudiant -> etudiant.getEncadrant() != null)
                .collect(Collectors.toMap(Etudiant::getId, etudiant -> etudiant.getEncadrant().getNomComplet()));
    }

    public Etudiant etudiant() {
        return stage.getEtudiant();
    }

    // Moyenne des étapes : elles comptent toutes autant
    public int avancement() {
        return (int) Math.round(etapes.stream().mapToInt(Etape::getAvancement).average().orElse(0));
    }

    public boolean enRetard() {
        return stage.getStatut() == StatutStage.EN_COURS && avancement() + TOLERANCE < tempsEcoule;
    }

    public long aValider() {
        return etapes.stream().filter(etape -> etape.getStatut() == StatutEtape.TERMINEE).count();
    }
}
