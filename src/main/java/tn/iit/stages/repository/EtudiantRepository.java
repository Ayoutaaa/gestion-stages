package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    // @EntityGraph charge l'encadrant dans la même requête que les étudiants
    @Override
    @EntityGraph(attributePaths = "encadrant")
    List<Etudiant> findAll();

    @Override
    @EntityGraph(attributePaths = "encadrant")
    Optional<Etudiant> findById(Long id);

    Optional<Etudiant> findByMatricule(String matricule);

    Optional<Etudiant> findByEmail(String email);

    List<Etudiant> findByNomContainingIgnoreCase(String nom);

    // Les étudiants affectés à un enseignant
    List<Etudiant> findByEncadrantId(Long encadrantId);

    boolean existsByEncadrantId(Long encadrantId);

    // Les étudiants qui attendent encore un encadrant
    List<Etudiant> findByEncadrantIsNull();
}
