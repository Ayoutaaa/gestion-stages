package tn.iit.stages.dto;

import java.time.LocalDateTime;

import tn.iit.stages.entity.Livrable;

public record LivrableDto(Long id, String titre, String lien, String description, LocalDateTime dateDepot) {

    public static LivrableDto de(Livrable livrable) {
        return new LivrableDto(livrable.getId(), livrable.getTitre(), livrable.getLien(), livrable.getDescription(),
                livrable.getDateDepot());
    }
}
