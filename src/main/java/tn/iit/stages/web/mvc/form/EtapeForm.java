package tn.iit.stages.web.mvc.form;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.stages.entity.Etape;

public class EtapeForm {

    @NotBlank(message = "Écrivez le titre de l'étape")
    @Size(max = 150, message = "150 caractères au maximum")
    private String titre;

    @Size(max = 1000, message = "1000 caractères au maximum")
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLimite;

    public static EtapeForm depuis(Etape etape) {
        EtapeForm form = new EtapeForm();
        form.titre = etape.getTitre();
        form.description = etape.getDescription();
        form.dateLimite = etape.getDateLimite();
        return form;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateLimite() {
        return dateLimite;
    }

    public void setDateLimite(LocalDate dateLimite) {
        this.dateLimite = dateLimite;
    }
}
