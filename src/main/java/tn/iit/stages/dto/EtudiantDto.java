package tn.iit.stages.dto;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;

/** Un étudiant. « encadrantId » et « encadrant » sont vides tant qu'il n'a pas d'encadrant. */
public record EtudiantDto(Long id, String matricule, String nom, String prenom, String nomComplet, String email,
        String telephone, String filiere, Long encadrantId, String encadrant, boolean avecCompte) {

    public static EtudiantDto de(Etudiant etudiant, boolean avecCompte) {
        Enseignant encadrant = etudiant.getEncadrant();
        return new EtudiantDto(etudiant.getId(), etudiant.getMatricule(), etudiant.getNom(), etudiant.getPrenom(),
                etudiant.getNomComplet(), etudiant.getEmail(), etudiant.getTelephone(), etudiant.getFiliere(),
                encadrant == null ? null : encadrant.getId(),
                encadrant == null ? null : encadrant.getNomComplet(), avecCompte);
    }
}
