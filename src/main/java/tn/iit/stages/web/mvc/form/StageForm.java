package tn.iit.stages.web.mvc.form;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.stages.entity.Stage;

public class StageForm {

    @NotBlank(message = "Écrivez le sujet du stage")
    @Size(max = 200, message = "200 caractères au maximum")
    private String sujet;

    @Size(max = 2000, message = "2000 caractères au maximum")
    private String description;

    @NotNull(message = "Choisissez la date de début")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateDebut;

    @NotNull(message = "Choisissez la date de fin")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFin;

    @NotNull(message = "Choisissez un étudiant")
    private Long etudiantId;

    @NotNull(message = "Choisissez une entreprise")
    private Long entrepriseId;

    public static StageForm depuis(Stage stage) {
        StageForm form = new StageForm();
        form.sujet = stage.getSujet();
        form.description = stage.getDescription();
        form.dateDebut = stage.getDateDebut();
        form.dateFin = stage.getDateFin();
        form.etudiantId = stage.getEtudiant().getId();
        form.entrepriseId = stage.getEntreprise().getId();
        return form;
    }

    // Le service ajoute ensuite l'étudiant et l'entreprise
    public Stage versStage() {
        Stage stage = new Stage(sujet, dateDebut, dateFin, null, null);
        stage.setDescription(description);
        return stage;
    }

    public String getSujet() {
        return sujet;
    }

    public void setSujet(String sujet) {
        this.sujet = sujet;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }
}
