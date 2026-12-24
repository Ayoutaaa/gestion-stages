package tn.iit.stages.web.rest.admin;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.EntrepriseDto;
import tn.iit.stages.dto.saisie.EntrepriseSaisie;
import tn.iit.stages.service.EntrepriseService;

@RestController
@RequestMapping("/api/admin/entreprises")
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;

    public EntrepriseRestController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public List<EntrepriseDto> lister() {
        return entrepriseService.lister().stream().map(EntrepriseDto::de).toList();
    }

    @GetMapping("/{id}")
    public EntrepriseDto trouver(@PathVariable Long id) {
        return EntrepriseDto.de(entrepriseService.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDto creer(@Valid @RequestBody EntrepriseSaisie saisie) {
        return EntrepriseDto.de(entrepriseService.creer(saisie.versEntreprise()));
    }

    @PutMapping("/{id}")
    public EntrepriseDto modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseSaisie saisie) {
        return EntrepriseDto.de(entrepriseService.modifier(id, saisie.versEntreprise()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
    }
}
