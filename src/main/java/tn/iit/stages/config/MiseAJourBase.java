package tn.iit.stages.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Au démarrage : adapte une base créée avec les anciens statuts (PLANIFIE, TERMINE) au nouveau cycle de vie.
 * Hibernate ajoute les tables et les colonnes, mais ne change jamais le type d'une colonne existante.
 * Sur une base déjà à jour, rien ne change.
 */
@Component
@Profile("!test")
@Order(1)
public class MiseAJourBase implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public MiseAJourBase(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        List<String> type = jdbc.queryForList("SELECT data_type FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = 'stage' AND column_name = 'statut'", String.class);
        // L'ancienne colonne était une liste fermée des quatre anciens statuts
        if (type.contains("enum")) {
            jdbc.execute("ALTER TABLE stage MODIFY statut VARCHAR(30) NOT NULL");
        }
        jdbc.update("UPDATE stage SET statut = 'AFFECTE' WHERE statut = 'PLANIFIE' "
                + "AND etudiant_id IN (SELECT id FROM etudiant WHERE encadrant_id IS NOT NULL)");
        jdbc.update("UPDATE stage SET statut = 'INITIAL' WHERE statut = 'PLANIFIE'");
        jdbc.update("UPDATE stage SET statut = 'SOUTENU' WHERE statut = 'TERMINE'");
    }
}