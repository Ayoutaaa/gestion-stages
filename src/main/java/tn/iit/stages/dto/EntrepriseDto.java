package tn.iit.stages.dto;

import tn.iit.stages.entity.Entreprise;

public record EntrepriseDto(Long id, String nom, String secteur, String adresse, String email, String telephone) {

    public static EntrepriseDto de(Entreprise entreprise) {
        return new EntrepriseDto(entreprise.getId(), entreprise.getNom(), entreprise.getSecteur(),
                entreprise.getAdresse(), entreprise.getEmail(), entreprise.getTelephone());
    }
}
