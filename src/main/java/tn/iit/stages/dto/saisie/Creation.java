package tn.iit.stages.dto.saisie;

import jakarta.validation.groups.Default;

/** Règles vérifiées seulement à la création : le premier mot de passe est obligatoire, les suivants non. */
public interface Creation extends Default {
}
