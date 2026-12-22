package tn.iit.stages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.stages.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);
}
