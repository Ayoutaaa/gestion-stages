package tn.iit.stages.dto;

import tn.iit.stages.entity.Etudiant;

/** Un choix de la liste « Étudiant » du formulaire de stage. Le matricule distingue deux étudiants de même nom. */
public record EtudiantSansStageDto(Long id, String nomComplet, String matricule) {

    public static EtudiantSansStageDto de(Etudiant etudiant) {
        return new EtudiantSansStageDto(etudiant.getId(), etudiant.getNomComplet(), etudiant.getMatricule());
    }
}
