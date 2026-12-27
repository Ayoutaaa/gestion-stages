package tn.iit.stages.entity;

import java.util.Set;

/** Le cycle de vie d'un stage. Un stage ne peut passer qu'à l'un de ses états suivants. */
public enum StatutStage {
    INITIAL,
    AFFECTE,
    DEMARRE,
    EN_COURS,
    PRET_SOUTENANCE,
    SOUTENANCE_PLANIFIEE,
    SOUTENU,
    ANNULE;

    public Set<StatutStage> suivants() {
        return switch (this) {
            case INITIAL -> Set.of(AFFECTE, ANNULE);
            // Le rejet ramène le stage à l'état initial
            case AFFECTE -> Set.of(INITIAL, DEMARRE, ANNULE);
            case DEMARRE -> Set.of(EN_COURS, ANNULE);
            case EN_COURS -> Set.of(PRET_SOUTENANCE, ANNULE);
            case PRET_SOUTENANCE -> Set.of(SOUTENANCE_PLANIFIEE, ANNULE);
            case SOUTENANCE_PLANIFIEE -> Set.of(SOUTENU, ANNULE);
            case SOUTENU -> Set.of();
            // L'administrateur peut réactiver un stage annulé par erreur
            case ANNULE -> Set.of(INITIAL);
        };
    }

    /** L'état qui suit dans le déroulement normal, ou null à la fin et après une annulation. */
    public StatutStage prochain() {
        return this == SOUTENU || this == ANNULE ? null : values()[ordinal() + 1];
    }

    public boolean peutPasserA(StatutStage statut) {
        return suivants().contains(statut);
    }

    /** Un stage soutenu ou annulé est clos : ses étapes ne changent plus. */
    public boolean estClos() {
        return this == SOUTENU || this == ANNULE;
    }

    /** L'étudiant déclare son avancement seulement quand le stage est démarré ou en cours. */
    public boolean accepteAvancement() {
        return this == DEMARRE || this == EN_COURS;
    }
}