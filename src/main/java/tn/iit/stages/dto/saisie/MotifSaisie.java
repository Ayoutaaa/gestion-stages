package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.Size;

/** L'explication facultative d'un refus. */
public record MotifSaisie(@Size(max = 500, message = "500 caractères au maximum") String motif) {
}
