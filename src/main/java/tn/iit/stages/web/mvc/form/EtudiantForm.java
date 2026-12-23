package tn.iit.stages.web.mvc.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import tn.iit.stages.entity.Etudiant;

public class EtudiantForm {

    @NotBlank(message = "Écrivez le matricule")
    @Size(max = 20, message = "20 caractères au maximum")
    private String matricule;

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
    private String filiere;

    // Obligatoire à la création, facultatif à la modification
    @Pattern(regexp = "^$|.{8,72}", message = "Entre 8 et 72 caractères")
    private String motDePasse;

    public static EtudiantForm depuis(Etudiant etudiant) {
        EtudiantForm form = new EtudiantForm();
        form.matricule = etudiant.getMatricule();
        form.nom = etudiant.getNom();
        form.prenom = etudiant.getPrenom();
        form.email = etudiant.getEmail();
        form.telephone = etudiant.getTelephone();
        form.filiere = etudiant.getFiliere();
        return form;
    }

    public Etudiant versEtudiant() {
        Etudiant etudiant = new Etudiant(matricule, nom, prenom, email, filiere);
        etudiant.setTelephone(telephone);
        return etudiant;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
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

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
