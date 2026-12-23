package tn.iit.stages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Accès à l'application : un email, un mot de passe chiffré et un rôle. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"role", "personne_id"}))
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // Toujours chiffré avec BCrypt, jamais en clair
    @Column(nullable = false, length = 100)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // Id de l'étudiant ou de l'enseignant ; vide pour l'administrateur
    @Column(name = "personne_id")
    private Long personneId;

    protected Compte() {
    }

    public Compte(String email, String motDePasse, Role role, Long personneId) {
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.personneId = personneId;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Role getRole() {
        return role;
    }

    public Long getPersonneId() {
        return personneId;
    }
}
