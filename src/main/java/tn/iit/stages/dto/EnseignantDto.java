package tn.iit.stages.dto;

import tn.iit.stages.entity.Enseignant;

/** Un enseignant, sans son mot de passe et sans la liste de ses étudiants. */
public record EnseignantDto(Long id, String nom, String prenom, String nomComplet, String email, String telephone,
        String specialite) {

    public static EnseignantDto de(Enseignant enseignant) {
        return new EnseignantDto(enseignant.getId(), enseignant.getNom(), enseignant.getPrenom(),
                enseignant.getNomComplet(), enseignant.getEmail(), enseignant.getTelephone(),
                enseignant.getSpecialite());
    }
}
