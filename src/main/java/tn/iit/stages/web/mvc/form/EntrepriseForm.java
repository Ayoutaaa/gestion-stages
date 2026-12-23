package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Entreprise;

public class EntrepriseForm {

    @NotBlank(message = "Écrivez le nom de l'entreprise")
    @Size(max = 100, message = "100 caractères au maximum")
    private String nom;

    @Size(max = 100, message = "100 caractères au maximum")
    private String secteur;

    @Size(max = 255, message = "255 caractères au maximum")
    private String adresse;

    @Email(message = "Écrivez une adresse email valide")
    @Size(max = 100, message = "100 caractères au maximum")
    private String email;

    @Size(max = 20, message = "20 caractères au maximum")
    private String telephone;

    public static EntrepriseForm depuis(Entreprise entreprise) {
        EntrepriseForm form = new EntrepriseForm();
        form.nom = entreprise.getNom();
        form.secteur = entreprise.getSecteur();
        form.adresse = entreprise.getAdresse();
        form.email = entreprise.getEmail();
        form.telephone = entreprise.getTelephone();
        return form;
    }

    public Entreprise versEntreprise() {
        Entreprise entreprise = new Entreprise(nom, secteur, adresse);
        entreprise.setEmail(email);
        entreprise.setTelephone(telephone);
        return entreprise;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getSecteur() {
        return secteur;
    }

    public void setSecteur(String secteur) {
        this.secteur = secteur;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
