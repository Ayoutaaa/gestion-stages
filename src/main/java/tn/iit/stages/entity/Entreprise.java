package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Size(max = 100)
    @Column(length = 100)
    private String secteur;

    @Size(max = 255)
    private String adresse;

    @Email
    @Size(max = 100)
    @Column(length = 100)
    private String email;

    @Size(max = 20)
    @Column(length = 20)
    private String telephone;

    // Constructeur sans argument exigé par JPA
    public Entreprise() {
    }

    public Entreprise(String nom, String secteur, String adresse) {
        this.nom = nom;
        this.secteur = secteur;
        this.adresse = adresse;
    }


}
