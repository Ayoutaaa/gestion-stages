package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
public class Etudiant extends Personne {

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String matricule;

    @Size(max = 100)
    @Column(length = 100)
    private String filiere;

    // Vide tant que l'administrateur n'a pas affecté d'enseignant
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encadrant_id")
    private Enseignant encadrant;

    public Etudiant() {
    }

    public Etudiant(String matricule, String nom, String prenom, String email, String filiere) {
        super(nom, prenom, email);
        this.matricule = matricule;
        this.filiere = filiere;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public Enseignant getEncadrant() {
        return encadrant;
    }

    public void setEncadrant(Enseignant encadrant) {
        this.encadrant = encadrant;
    }
}