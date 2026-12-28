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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Etape {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 1000)
    @Column(length = 1000)
    private String description;

    // Position de l'étape dans le stage : 1, 2, 3...
    @Min(1)
    @Column(nullable = false)
    private int ordre;

    private LocalDate dateLimite;

    // Pourcentage déclaré par l'étudiant
    @Min(0)
    @Max(100)
    @Column(nullable = false)
    private int avancement;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEtape statut = StatutEtape.A_FAIRE;

    // Remplie quand l'encadrant valide l'étape
    private LocalDate dateValidation;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private Stage stage;

    public Etape() {
    }

    public Etape(String titre, int ordre, LocalDate dateLimite) {
        this.titre = titre;
        this.ordre = ordre;
        this.dateLimite = dateLimite;
    }

}