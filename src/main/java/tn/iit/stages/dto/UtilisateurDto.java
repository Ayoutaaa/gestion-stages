package tn.iit.stages.dto;

import tn.iit.stages.entity.Role;
import tn.iit.stages.security.Utilisateur;

/** L'utilisateur connecté : Angular s'en sert pour choisir le menu à afficher. */
public record UtilisateurDto(String email, String nomComplet, Role role) {

    public static UtilisateurDto de(Utilisateur utilisateur) {
        return new UtilisateurDto(utilisateur.getUsername(), utilisateur.getNomComplet(), utilisateur.getRole());
    }
}
