package tn.iit.stages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.StatutDemande;

public interface DemandeRepository extends JpaRepository<DemandeEncadrement, Long> {

    @EntityGraph(attributePaths = "enseignant")
    List<DemandeEncadrement> findByEtudiantIdOrderByDateDemandeDesc(Long etudiantId);

    @EntityGraph(attributePaths = "etudiant")
    List<DemandeEncadrement> findByEnseignantIdOrderByDateDemandeDesc(Long enseignantId);

    List<DemandeEncadrement> findByEtudiantIdAndStatut(Long etudiantId, StatutDemande statut);

    Optional<DemandeEncadrement> findFirstByEtudiantIdAndEnseignantIdAndStatutOrderByDateDemandeDesc(
            Long etudiantId, Long enseignantId, StatutDemande statut);

    long countByEnseignantIdAndStatut(Long enseignantId, StatutDemande statut);

    void deleteByEtudiantId(Long etudiantId);

    void deleteByEnseignantId(Long enseignantId);
}
