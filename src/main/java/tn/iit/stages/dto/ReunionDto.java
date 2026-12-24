package tn.iit.stages.dto;

import java.time.LocalDateTime;

import tn.iit.stages.entity.Reunion;

public record ReunionDto(Long id, LocalDateTime dateHeure, String lieu, String ordreDuJour, String compteRendu) {

    public static ReunionDto de(Reunion reunion) {
        return new ReunionDto(reunion.getId(), reunion.getDateHeure(), reunion.getLieu(), reunion.getOrdreDuJour(),
                reunion.getCompteRendu());
    }
}
