package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.StageRepository;

@Service
@Transactional
public class EtudiantService {

    private final EtudiantRepository etudiants;
    private final StageRepository stages;
    private final EnseignantService enseignantService;

    public EtudiantService(EtudiantRepository etudiants, StageRepository stages,
                           EnseignantService enseignantService) {
        this.etudiants = etudiants;
        this.stages = stages;
        this.enseignantService = enseignantService;
    }

    @Transactional(readOnly = true)
    public List<Etudiant> lister() {
        return etudiants.findAll();
    }

    @Transactional(readOnly = true)
    public List<Etudiant> listerParEncadrant(Long enseignantId) {
        return etudiants.findByEncadrantId(enseignantId);
    }

    @Transactional(readOnly = true)
    public Etudiant trouver(Long id) {
        return etudiants.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable : " + id));
    }

    public Etudiant creer(Etudiant etudiant) {
        verifierUnicite(etudiant, null);
        return etudiants.save(etudiant);
    }

    public Etudiant modifier(Long id, Etudiant donnees) {
        Etudiant etudiant = trouver(id);
        verifierUnicite(donnees, id);
        etudiant.setMatricule(donnees.getMatricule());
        etudiant.setNom(donnees.getNom());
        etudiant.setPrenom(donnees.getPrenom());
        etudiant.setEmail(donnees.getEmail());
        etudiant.setTelephone(donnees.getTelephone());
        etudiant.setFiliere(donnees.getFiliere());
        return etudiant;
    }

    public Etudiant affecterEncadrant(Long etudiantId, Long enseignantId) {
        Etudiant etudiant = trouver(etudiantId);
        etudiant.setEncadrant(enseignantService.trouver(enseignantId));
        return etudiant;
    }

    public void supprimer(Long id) {
        Etudiant etudiant = trouver(id);
        if (stages.existsByEtudiantId(id)) {
            throw new RegleMetierException("Cet étudiant a un stage : suppression impossible");
        }
        etudiants.delete(etudiant);
    }

    private void verifierUnicite(Etudiant donnees, Long id) {
        etudiants.findByMatricule(donnees.getMatricule())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new RegleMetierException("Un étudiant a déjà ce matricule");
                });
        etudiants.findByEmail(donnees.getEmail())
                .filter(autre -> !autre.getId().equals(id))
                .ifPresent(autre -> {
                    throw new RegleMetierException("Un étudiant utilise déjà cet email");
                });
    }
}