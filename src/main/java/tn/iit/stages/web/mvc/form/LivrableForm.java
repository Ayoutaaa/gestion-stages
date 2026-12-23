package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class LivrableForm {

    @NotBlank(message = "Écrivez le titre du livrable")
    @Size(max = 150, message = "150 caractères au maximum")
    private String titre;

    @NotBlank(message = "Collez le lien du livrable")
    @Size(max = 500, message = "500 caractères au maximum")
    // Seulement http ou https : un lien « javascript: » exécuterait du code chez l'encadrant
    @Pattern(regexp = "^$|(?i)https?://\\S+", message = "Le lien doit commencer par http:// ou https://")
    private String lien;

    @Size(max = 1000, message = "1000 caractères au maximum")
    private String description;

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getLien() {
        return lien;
    }

    public void setLien(String lien) {
        this.lien = lien;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
