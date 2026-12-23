package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Enseignant;

public class EnseignantForm {

    @NotBlank(message = "Écrivez le nom")
    @Size(max = 50, message = "50 caractères au maximum")
    private String nom;

    @NotBlank(message = "Écrivez le prénom")
    @Size(max = 50, message = "50 caractères au maximum")
    private String prenom;

    @NotBlank(message = "Écrivez l'email")
    @Email(message = "Écrivez une adresse email valide")
    @Size(max = 100, message = "100 caractères au maximum")
    private String email;

    @Size(max = 20, message = "20 caractères au maximum")
    private String telephone;

    @Size(max = 100, message = "100 caractères au maximum")
    private String specialite;

    // Obligatoire à la création, facultatif à la modification
    @Pattern(regexp = "^$|.{8,72}", message = "Entre 8 et 72 caractères")
    private String motDePasse;

    public static EnseignantForm depuis(Enseignant enseignant) {
        EnseignantForm form = new EnseignantForm();
        form.nom = enseignant.getNom();
        form.prenom = enseignant.getPrenom();
        form.email = enseignant.getEmail();
        form.telephone = enseignant.getTelephone();
        form.specialite = enseignant.getSpecialite();
        return form;
    }

    public Enseignant versEnseignant() {
        Enseignant enseignant = new Enseignant(nom, prenom, email, specialite);
        enseignant.setTelephone(telephone);
        return enseignant;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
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

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
