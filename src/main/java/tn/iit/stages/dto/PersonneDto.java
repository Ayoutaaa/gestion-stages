package tn.iit.stages.dto;

import tn.iit.stages.entity.Personne;

/** Seulement de quoi afficher une personne et lui écrire. */
public record PersonneDto(Long id, String nomComplet, String email) {

    public static PersonneDto de(Personne personne) {
        return personne == null ? null
                : new PersonneDto(personne.getId(), personne.getNomComplet(), personne.getEmail());
    }
}
