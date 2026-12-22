package tn.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.StatutEtape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

    List<Etape> findByStageIdOrderByOrdre(Long stageId);

    long countByStageIdAndStatut(Long stageId, StatutEtape statut);
}
