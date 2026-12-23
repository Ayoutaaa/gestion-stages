package tn.iit.stages.entity;

import java.time.LocalDate;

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
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.time.LocalDateTime;
@Entity
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String sujet;

    @Size(max = 2000)
    @Column(length = 2000)
    private String description;

    @NotNull
    @Column(nullable = false)
    private LocalDate dateDebut;

    @NotNull
    @Column(nullable = false)
    private LocalDate dateFin;

    @NotNull
    @Enumerated(EnumType.STRING)
    // Du texte simple : MySQL créerait sinon une liste fermée, impossible à compléter ensuite
    @Column(nullable = false, columnDefinition = "varchar(30)")
    private StatutStage statut = StatutStage.INITIAL;

    // Remplie quand la soutenance est planifiée
    private LocalDateTime dateSoutenance;

    // « unique » : un étudiant a un seul stage
    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false, unique = true)
    private Etudiant etudiant;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    // Le suivi n'existe pas sans le stage : il est enregistré et supprimé avec lui
    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre")
    private List<Etape> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateHeure")
    private List<Reunion> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateCreation DESC")
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateDepot DESC")
    private List<Livrable> livrables = new ArrayList<>();

    // Constructeur sans argument exigé par JPA
    public Stage() {
    }

    public Stage(String sujet, LocalDate dateDebut, LocalDate dateFin, Etudiant etudiant, Entreprise entreprise) {
        this.sujet = sujet;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public Long getId() {
        return id;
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

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateSoutenance() {
        return dateSoutenance;
    }

    public void setDateSoutenance(LocalDateTime dateSoutenance) {
        this.dateSoutenance = dateSoutenance;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    // Ces méthodes gardent les deux côtés de chaque relation cohérents
    public void ajouterEtape(Etape etape) {
        etapes.add(etape);
        etape.setStage(this);
    }

    public void retirerEtape(Etape etape) {
        etapes.remove(etape);
        etape.setStage(null);
    }

    public void ajouterReunion(Reunion reunion) {
        reunions.add(reunion);
        reunion.setStage(this);
    }

    public void retirerReunion(Reunion reunion) {
        reunions.remove(reunion);
        reunion.setStage(null);
    }

    public void ajouterObservation(Observation observation) {
        observations.add(observation);
        observation.setStage(this);
    }

    public void retirerObservation(Observation observation) {
        observations.remove(observation);
        observation.setStage(null);
    }

    public void ajouterLivrable(Livrable livrable) {
        livrables.add(livrable);
        livrable.setStage(this);
    }

    public void retirerLivrable(Livrable livrable) {
        livrables.remove(livrable);
        livrable.setStage(null);
    }

    public List<Etape> getEtapes() {
        return etapes;
    }

    public List<Reunion> getReunions() {
        return reunions;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public List<Livrable> getLivrables() {
        return livrables;
    }

}
