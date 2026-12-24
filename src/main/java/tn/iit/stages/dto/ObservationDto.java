package tn.iit.stages.dto;

import java.time.LocalDateTime;

import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.TypeObservation;

public record ObservationDto(Long id, TypeObservation type, String contenu, LocalDateTime dateCreation) {

    public static ObservationDto de(Observation observation) {
        return new ObservationDto(observation.getId(), observation.getType(), observation.getContenu(),
                observation.getDateCreation());
    }
}
