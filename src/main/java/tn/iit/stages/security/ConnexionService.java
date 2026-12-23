package tn.iit.stages.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import tn.iit.stages.entity.Compte;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.CompteRepository;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;

/** Dit à Spring Security où trouver les utilisateurs : dans la table compte. */
@Service
public class ConnexionService implements UserDetailsService {

    private final CompteRepository comptes;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public ConnexionService(CompteRepository comptes, EtudiantService etudiantService,
            EnseignantService enseignantService) {
        this.comptes = comptes;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Compte compte = comptes.findByEmail(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable"));
        try {
            return new Utilisateur(compte, nomDe(compte));
        } catch (RessourceIntrouvableException e) {
            // La personne a été supprimée sans son compte
            throw new UsernameNotFoundException("Compte sans personne", e);
        }
    }

    private String nomDe(Compte compte) {
        return switch (compte.getRole()) {
            case ADMIN -> "Administration";
            case ENSEIGNANT -> enseignantService.trouver(compte.getPersonneId()).getNomComplet();
            case ETUDIANT -> etudiantService.trouver(compte.getPersonneId()).getNomComplet();
        };
    }
}
