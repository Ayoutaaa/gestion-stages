package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.TypeObservation;

public record ObservationSaisie(
        @NotNull(message = "Choisissez le type") TypeObservation type,
        @NotBlank(message = "Écrivez votre message")
        @Size(max = 2000, message = "2000 caractères au maximum") String contenu) {
}
