package tn.iit.stages.web.rest.admin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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

import tn.iit.stages.dto.EnseignantAdminDto;
import tn.iit.stages.dto.EnseignantDto;
import tn.iit.stages.dto.saisie.Creation;
import tn.iit.stages.dto.saisie.EnseignantSaisie;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EtudiantService;

@RestController
@RequestMapping("/api/admin/enseignants")
public class EnseignantRestController {

    private final EnseignantService enseignantService;
    private final EtudiantService etudiantService;
    private final CompteService compteService;

    public EnseignantRestController(EnseignantService enseignantService, EtudiantService etudiantService,
            CompteService compteService) {
        this.enseignantService = enseignantService;
        this.etudiantService = etudiantService;
        this.compteService = compteService;
    }

    @GetMapping
    public List<EnseignantAdminDto> lister() {
        Set<Long> avecCompte = compteService.personnesAvecCompte(Role.ENSEIGNANT);
        Map<Long, List<String>> suivis = etudiantService.lister().stream()
                .filter(etudiant -> etudiant.getEncadrant() != null)
                .collect(Collectors.groupingBy(etudiant -> etudiant.getEncadrant().getId(),
                        Collectors.mapping(Etudiant::getNomComplet, Collectors.toList())));
        return enseignantService.lister().stream()
                .map(enseignant -> new EnseignantAdminDto(EnseignantDto.de(enseignant),
                        avecCompte.contains(enseignant.getId()), suivis.getOrDefault(enseignant.getId(), List.of())))
                .toList();
    }

    @GetMapping("/{id}")
    public EnseignantDto trouver(@PathVariable Long id) {
        return EnseignantDto.de(enseignantService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnseignantDto creer(@Validated(Creation.class) @RequestBody EnseignantSaisie saisie) {
        return EnseignantDto.de(compteService.inscrireEnseignant(saisie.versEnseignant(), saisie.motDePasse()));
    }

    // Sans mot de passe, l'enseignant garde l'ancien
    @PutMapping("/{id}")
    public EnseignantDto modifier(@PathVariable Long id, @Valid @RequestBody EnseignantSaisie saisie) {
        compteService.modifierEnseignant(id, saisie.versEnseignant(), saisie.motDePasse());
        return trouver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        compteService.supprimerEnseignant(id);
    }
}
