package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;

@Service
@Transactional
public class EnseignantService {

    private final EnseignantRepository enseignants;
    private final EtudiantRepository etudiants;

    public EnseignantService(EnseignantRepository enseignants, EtudiantRepository etudiants) {
        this.enseignants = enseignants;
        this.etudiants = etudiants;
    }

    @Transactional(readOnly = true)
    public List<Enseignant> lister() {
        return enseignants.findAll();
    }

    @Transactional(readOnly = true)
    public Enseignant trouver(Long id) {
        return enseignants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Enseignant introuvable : " + id));
    }

    public Enseignant creer(Enseignant enseignant) {
        verifierEmail(enseignant.getEmail(), null);
        return enseignants.save(enseignant);
    }

    public Enseignant modifier(Long id, Enseignant donnees) {
        Enseignant enseignant = trouver(id);
        verifierEmail(donnees.getEmail(), id);
        enseignant.setNom(donnees.getNom());
        enseignant.setPrenom(donnees.getPrenom());
        enseignant.setEmail(donnees.getEmail());
        enseignant.setTelephone(donnees.getTelephone());
        enseignant.setSpecialite(donnees.getSpecialite());
        return enseignant;
    }

    public void supprimer(Long id) {
        Enseignant enseignant = trouver(id);
        if (etudiants.existsByEncadrantId(id)) {
            throw new RegleMetierException("Cet enseignant encadre des étudiants : suppression impossible");
        }
        enseignants.delete(enseignant);
    }

    private void verifierEmail(String email, Long id) {
        enseignants.findByEmail(email)
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new RegleMetierException("Un enseignant utilise déjà cet email");
                });
    }
}