package tn.iit.stages.dto.saisie;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Livrable;

public record LivrableSaisie(
        @NotBlank(message = "Écrivez le titre du livrable")
        @Size(max = 150, message = "150 caractères au maximum") String titre,
        // Seulement http ou https : un lien « javascript: » exécuterait du code chez l'encadrant
        @NotBlank(message = "Collez le lien du livrable")
        @Size(max = 500, message = "500 caractères au maximum")
        @Pattern(regexp = "(?i)https?://\\S+", message = "Le lien doit commencer par http:// ou https://") String lien,
        @Size(max = 1000, message = "1000 caractères au maximum") String description) {

    public Livrable versLivrable() {
        Livrable livrable = new Livrable(titre, lien);
        livrable.setDescription(description);
        return livrable;
    }
}
