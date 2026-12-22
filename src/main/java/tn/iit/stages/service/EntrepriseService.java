package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class EntrepriseService {

    private final EntrepriseRepository entreprises;
    private final StageRepository stages;

    public EntrepriseService(EntrepriseRepository entreprises, StageRepository stages) {
        this.entreprises = entreprises;
        this.stages = stages;
    }

    @Transactional(readOnly = true)
    public List<Entreprise> lister() {
        return entreprises.findAll();
    }

    @Transactional(readOnly = true)
    public Entreprise trouver(Long id) {
        return entreprises.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Entreprise introuvable : " + id));
    }

    public Entreprise creer(Entreprise entreprise) {
        verifierNom(entreprise.getNom(), null);
        return entreprises.save(entreprise);
    }

    public Entreprise modifier(Long id, Entreprise donnees) {
        Entreprise entreprise = trouver(id);
        verifierNom(donnees.getNom(), id);
        entreprise.setNom(donnees.getNom());
        entreprise.setSecteur(donnees.getSecteur());
        entreprise.setAdresse(donnees.getAdresse());
        entreprise.setEmail(donnees.getEmail());
        entreprise.setTelephone(donnees.getTelephone());
        return entreprise;
    }

    public void supprimer(Long id) {
        Entreprise entreprise = trouver(id);
        if (stages.existsByEntrepriseId(id)) {
            throw new RegleMetierException("Cette entreprise a des stages : suppression impossible");
        }
        entreprises.delete(entreprise);
    }

    // Le nom est refusé s'il appartient déjà à une autre entreprise
    private void verifierNom(String nom, Long id) {
        entreprises.findByNom(nom)
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new RegleMetierException("Une entreprise porte déjà ce nom");
                });
    }
}
