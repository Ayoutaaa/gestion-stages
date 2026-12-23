package tn.iit.stages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.stages.entity.DemandeEncadrement;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutDemande;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.repository.DemandeRepository;

/** Les demandes d'encadrement : l'étudiant demande, l'enseignant accepte ou refuse. */
@Service
@Transactional
public class DemandeService {

    private static final int LONGUEUR_MOTIF = 500;

    private final DemandeRepository demandes;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final StageService stageService;

    public DemandeService(DemandeRepository demandes, EtudiantService etudiantService,
                          EnseignantService enseignantService, StageService stageService) {
        this.demandes = demandes;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.stageService = stageService;
    }

    // ----- Consulter -----

    @Transactional(readOnly = true)
    public List<DemandeEncadrement> listerParEtudiant(Long etudiantId) {
        return demandes.findByEtudiantIdOrderByDateDemandeDesc(etudiantId);
    }

    @Transactional(readOnly = true)
    public List<DemandeEncadrement> listerParEnseignant(Long enseignantId) {
        return demandes.findByEnseignantIdOrderByDateDemandeDesc(enseignantId);
    }

    @Transactional(readOnly = true)
    public long compterEnAttente(Long enseignantId) {
        return demandes.countByEnseignantIdAndStatut(enseignantId, StatutDemande.EN_ATTENTE);
    }

    // ----- Côté étudiant -----

    // L'étudiant peut demander à plusieurs enseignants : le premier qui accepte devient son encadrant
    public DemandeEncadrement envoyer(Long etudiantId, Long enseignantId, String message) {
        Etudiant etudiant = etudiantService.verrouiller(etudiantId);
        if (etudiant.getEncadrant() != null) {
            throw new RegleMetierException("Vous avez déjà un encadrant");
        }
        Enseignant enseignant = enseignantService.trouver(enseignantId);
        boolean dejaDemande = demandes.findByEtudiantIdAndStatut(etudiantId, StatutDemande.EN_ATTENTE).stream()
                .anyMatch(demande -> demande.getEnseignant().getId().equals(enseignantId));
        if (dejaDemande) {
            throw new RegleMetierException("Vous avez déjà une demande en attente chez " + enseignant.getNomComplet());
        }
        return demandes.save(new DemandeEncadrement(etudiant, enseignant, message));
    }

    public void annuler(Long id, Long etudiantId) {
        DemandeEncadrement demande = demandes.findById(id)
                .filter(trouvee -> trouvee.getEtudiant().getId().equals(etudiantId))
                .orElseThrow(() -> introuvable(id));
        verifierEnAttente(demande);
        demande.repondre(StatutDemande.ANNULEE, null);
    }

    // ----- Côté enseignant -----

    public Etudiant accepter(Long id, Long enseignantId) {
        DemandeEncadrement demande = demandeRecue(id, enseignantId);
        // Le verrou empêche deux enseignants d'accepter le même étudiant en même temps
        Etudiant etudiant = etudiantService.verrouiller(demande.getEtudiant().getId());
        verifierEnAttente(demande);
        if (etudiant.getEncadrant() != null) {
            throw new RegleMetierException(etudiant.getNomComplet() + " a déjà un encadrant");
        }
        demande.repondre(StatutDemande.ACCEPTEE, null);
        return etudiantService.affecterEncadrant(etudiant.getId(), enseignantId);
    }

    public void refuser(Long id, Long enseignantId, String motif) {
        DemandeEncadrement demande = demandeRecue(id, enseignantId);
        verifierEnAttente(demande);
        verifierMotif(motif);
        demande.repondre(StatutDemande.REFUSEE, motif);
    }

    // Avant le démarrage, l'encadrant peut encore rejeter l'affectation : le stage redevient « initial »
    public void rejeterAffectation(Long stageId, String motif) {
        verifierMotif(motif);
        Stage stage = stageService.trouver(stageId);
        if (stage.getStatut() != StatutStage.AFFECTE) {
            throw new RegleMetierException("Seul un stage affecté et pas encore démarré peut être rejeté");
        }
        Etudiant etudiant = stage.getEtudiant();
        demandes.findFirstByEtudiantIdAndEnseignantIdAndStatutOrderByDateDemandeDesc(
                        etudiant.getId(), etudiant.getEncadrant().getId(), StatutDemande.ACCEPTEE)
                .ifPresent(demande -> demande.repondre(StatutDemande.REFUSEE, motif));
        stageService.changerStatut(stageId, StatutStage.INITIAL);
    }

    // ----- Outils -----

    // Un enseignant ne répond qu'aux demandes qu'il a reçues : les autres sont « introuvables »
    private DemandeEncadrement demandeRecue(Long id, Long enseignantId) {
        return demandes.findById(id)
                .filter(demande -> demande.getEnseignant().getId().equals(enseignantId))
                .orElseThrow(() -> introuvable(id));
    }

    private RessourceIntrouvableException introuvable(Long id) {
        return new RessourceIntrouvableException("Demande introuvable : " + id);
    }

    private void verifierEnAttente(DemandeEncadrement demande) {
        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new RegleMetierException("Cette demande n'est plus en attente");
        }
    }

    private void verifierMotif(String motif) {
        if (motif != null && motif.length() > LONGUEUR_MOTIF) {
            throw new RegleMetierException("Le motif est trop long : " + LONGUEUR_MOTIF + " caractères au maximum");
        }
    }
}
