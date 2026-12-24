package tn.iit.stages.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonUnwrapped;

/** Une ligne de la liste de l'administrateur : l'enseignant, son accès et les noms de ses étudiants. */
public record EnseignantAdminDto(@JsonUnwrapped EnseignantDto enseignant, boolean avecCompte,
        List<String> etudiantsSuivis) {
}
