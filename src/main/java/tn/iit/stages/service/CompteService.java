package tn.iit.stages.service;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.repository.CompteRepository;

/**
 * Garde chaque personne et son compte de connexion cohérents.
 * Tout se passe dans une seule transaction : si le compte est refusé, la personne n'est pas enregistrée.
 */
@Service
@Transactional
public class CompteService {

    private final CompteRepository comptes;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final PasswordEncoder encodeur;

    public CompteService(CompteRepository comptes, EtudiantService etudiantService,
            EnseignantService enseignantService, PasswordEncoder encodeur) {
        this.comptes = comptes;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.encodeur = encodeur;
    }

    // ----- Étudiants -----

    public Etudiant inscrireEtudiant(Etudiant etudiant, String motDePasse) {
        Etudiant cree = etudiantService.creer(etudiant);
        synchroniser(Role.ETUDIANT, cree.getId(), cree.getEmail(), motDePasse);
        return cree;
    }

    public void modifierEtudiant(Long id, Etudiant donnees, String nouveauMotDePasse) {
        etudiantService.modifier(id, donnees);
        synchroniser(Role.ETUDIANT, id, donnees.getEmail(), nouveauMotDePasse);
    }

    public void supprimerEtudiant(Long id) {
        etudiantService.supprimer(id);
        comptes.findByRoleAndPersonneId(Role.ETUDIANT, id).ifPresent(comptes::delete);
    }

    // ----- Enseignants -----

    public Enseignant inscrireEnseignant(Enseignant enseignant, String motDePasse) {
        Enseignant cree = enseignantService.creer(enseignant);
        synchroniser(Role.ENSEIGNANT, cree.getId(), cree.getEmail(), motDePasse);
        return cree;
    }

    public void modifierEnseignant(Long id, Enseignant donnees, String nouveauMotDePasse) {
        enseignantService.modifier(id, donnees);
        synchroniser(Role.ENSEIGNANT, id, donnees.getEmail(), nouveauMotDePasse);
    }

    public void supprimerEnseignant(Long id) {
        enseignantService.supprimer(id);
        comptes.findByRoleAndPersonneId(Role.ENSEIGNANT, id).ifPresent(comptes::delete);
    }

    // ----- Comptes -----

    public void creerAdministrateur(String email, String motDePasse) {
        if (!comptes.existsByRole(Role.ADMIN)) {
            comptes.save(new Compte(email, encodeur.encode(motDePasse), Role.ADMIN, null));
        }
    }

    /** Ids des personnes de ce rôle qui peuvent se connecter. */
    @Transactional(readOnly = true)
    public Set<Long> personnesAvecCompte(Role role) {
        return comptes.findByRole(role).stream().map(Compte::getPersonneId).collect(Collectors.toSet());
    }

    // Sans mot de passe, un compte existant garde le sien et une personne sans compte reste sans accès
    private void synchroniser(Role role, Long personneId, String email, String motDePasse) {
        boolean nouveauMotDePasse = motDePasse != null && !motDePasse.isBlank();
        Compte compte = comptes.findByRoleAndPersonneId(role, personneId).orElse(null);
        if (compte == null && !nouveauMotDePasse) {
            return;
        }
        // BCrypt accepte 72 octets au maximum : une lettre accentuée en occupe deux
        if (nouveauMotDePasse && motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegleMetierException("Le mot de passe est trop long (les lettres accentuées comptent double)");
        }
        Long compteId = compte == null ? null : compte.getId();
        comptes.findByEmail(email)
                .filter(autre -> !autre.getId().equals(compteId))
                .ifPresent(autre -> {
                    throw new RegleMetierException("Un autre compte utilise déjà cet email");
                });
        if (compte == null) {
            comptes.save(new Compte(email, encodeur.encode(motDePasse), role, personneId));
            return;
        }
        compte.setEmail(email);
        if (nouveauMotDePasse) {
            compte.setMotDePasse(encodeur.encode(motDePasse));
        }
    }
}
