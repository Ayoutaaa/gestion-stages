package tn.iit.stages.dto;

import java.time.LocalDate;

import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.StatutEtape;

public record EtapeDto(Long id, String titre, String description, int ordre, LocalDate dateLimite, int avancement,
        StatutEtape statut, LocalDate dateValidation) {

    public static EtapeDto de(Etape etape) {
        return new EtapeDto(etape.getId(), etape.getTitre(), etape.getDescription(), etape.getOrdre(),
                etape.getDateLimite(), etape.getAvancement(), etape.getStatut(), etape.getDateValidation());
    }
}
