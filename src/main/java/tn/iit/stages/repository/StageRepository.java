package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;

import java.util.Collection;
public interface StageRepository extends JpaRepository<Stage, Long> {

    // @EntityGraph charge l'étudiant et l'entreprise dans la même requête que les stages
    @Override
    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findAll();

    @Override
    @EntityGraph(attributePaths = {"etudiant.encadrant", "entreprise"})
    Optional<Stage> findById(Long id);

    @EntityGraph(attributePaths = {"etudiant.encadrant", "entreprise"})
    Optional<Stage> findByEtudiantId(Long etudiantId);

    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findByEtudiantIdIn(Collection<Long> etudiantIds);
    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findByStatut(StatutStage statut);

    // Les stages suivis par un enseignant
    @Query("SELECT s FROM Stage s JOIN FETCH s.etudiant e JOIN FETCH s.entreprise WHERE e.encadrant.id = :encadrantId")
    List<Stage> findByEncadrant(@Param("encadrantId") Long encadrantId);

    boolean existsByEtudiantId(Long etudiantId);

    boolean existsByEntrepriseId(Long entrepriseId);

    // Statistiques de l'administrateur
    long countByStatut(StatutStage statut);

    @Query("SELECT s.entreprise.nom AS entreprise, COUNT(s) AS nombre FROM Stage s "
            + "GROUP BY s.entreprise.nom ORDER BY COUNT(s) DESC, s.entreprise.nom")
    List<StagesParEntreprise> compterParEntreprise();
}