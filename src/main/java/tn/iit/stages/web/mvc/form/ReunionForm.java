package tn.iit.stages.web.mvc.form;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.format.annotation.DateTimeFormat;

import tn.iit.stages.entity.Reunion;

public class ReunionForm {

    @NotNull(message = "Choisissez la date et l'heure")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime dateHeure;

    @Size(max = 255, message = "255 caractères au maximum")
    private String lieu;

    @Size(max = 500, message = "500 caractères au maximum")
    private String ordreDuJour;

    @Size(max = 2000, message = "2000 caractères au maximum")
    private String compteRendu;

    public static ReunionForm depuis(Reunion reunion) {
        ReunionForm form = new ReunionForm();
        form.dateHeure = reunion.getDateHeure();
        form.lieu = reunion.getLieu();
        form.ordreDuJour = reunion.getOrdreDuJour();
        form.compteRendu = reunion.getCompteRendu();
        return form;
    }

    public Reunion versReunion() {
        Reunion reunion = new Reunion(dateHeure, lieu, ordreDuJour);
        reunion.setCompteRendu(compteRendu);
        return reunion;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public String getOrdreDuJour() {
        return ordreDuJour;
    }

    public void setOrdreDuJour(String ordreDuJour) {
        this.ordreDuJour = ordreDuJour;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public void setCompteRendu(String compteRendu) {
        this.compteRendu = compteRendu;
    }
}
