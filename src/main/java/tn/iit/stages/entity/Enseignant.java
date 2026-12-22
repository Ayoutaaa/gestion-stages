package tn.iit.stages.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Size;

@Entity
public class Enseignant extends Personne {

    @Size(max = 100)
    @Column(length = 100)
    private String specialite;

    // La clé étrangère est dans la table etudiant (attribut « encadrant »)
    @OneToMany(mappedBy = "encadrant")
    private List<Etudiant> etudiants = new ArrayList<>();

    public Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email, String specialite) {
        super(nom, prenom, email);
        this.specialite = specialite;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }
}