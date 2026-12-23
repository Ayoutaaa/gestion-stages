package tn.iit.stages.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Un étudiant demande à un enseignant de l'encadrer ; l'enseignant accepte ou refuse. */
@Entity
public class DemandeEncadrement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

    @Size(max = 1000)
    @Column(length = 1000)
    private String message;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20)")
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    // Explication facultative de l'enseignant quand il refuse
    @Size(max = 500)
    @Column(length = 500)
    private String motif;

    @NotNull
    @Column(nullable = false)
    private LocalDateTime dateDemande = LocalDateTime.now();

    private LocalDateTime dateReponse;

    public DemandeEncadrement() {
    }

    public DemandeEncadrement(Etudiant etudiant, Enseignant enseignant, String message) {
        this.etudiant = etudiant;
        this.enseignant = enseignant;
        this.message = message;
    }

    // Change le statut et retient le moment de la réponse
    public void repondre(StatutDemande reponse, String motif) {
        this.statut = reponse;
        this.motif = motif;
        this.dateReponse = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public String getMessage() {
        return message;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public LocalDateTime getDateReponse() {
        return dateReponse;
    }
}