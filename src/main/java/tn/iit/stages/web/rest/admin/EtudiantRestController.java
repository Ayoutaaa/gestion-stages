package tn.iit.stages.web.rest.admin;

import java.util.List;
import java.util.Set;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.EtudiantDto;
import tn.iit.stages.dto.saisie.Creation;
import tn.iit.stages.dto.saisie.EncadrantSaisie;
import tn.iit.stages.dto.saisie.EtudiantSaisie;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.EtudiantService;

@RestController
@RequestMapping("/api/admin/etudiants")
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final CompteService compteService;

    public EtudiantRestController(EtudiantService etudiantService, CompteService compteService) {
        this.etudiantService = etudiantService;
        this.compteService = compteService;
    }

    @GetMapping
    public List<EtudiantDto> lister() {
        Set<Long> avecCompte = compteService.personnesAvecCompte(Role.ETUDIANT);
        return etudiantService.lister().stream()
                .map(etudiant -> EtudiantDto.de(etudiant, avecCompte.contains(etudiant.getId()))).toList();
    }

    @GetMapping("/{id}")
    public EtudiantDto trouver(@PathVariable Long id) {
        return versDto(etudiantService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantDto creer(@Validated(Creation.class) @RequestBody EtudiantSaisie saisie) {
        return versDto(compteService.inscrireEtudiant(saisie.versEtudiant(), saisie.motDePasse()));
    }

    // Sans mot de passe, l'étudiant garde l'ancien
    @PutMapping("/{id}")
    public EtudiantDto modifier(@PathVariable Long id, @Valid @RequestBody EtudiantSaisie saisie) {
        compteService.modifierEtudiant(id, saisie.versEtudiant(), saisie.motDePasse());
        return trouver(id);
    }

    @PutMapping("/{id}/encadrant")
    public EtudiantDto affecterEncadrant(@PathVariable Long id, @Valid @RequestBody EncadrantSaisie saisie) {
        etudiantService.affecterEncadrant(id, saisie.enseignantId());
        return trouver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        compteService.supprimerEtudiant(id);
    }

    private EtudiantDto versDto(Etudiant etudiant) {
        return EtudiantDto.de(etudiant,
                compteService.personnesAvecCompte(Role.ETUDIANT).contains(etudiant.getId()));
    }
}
