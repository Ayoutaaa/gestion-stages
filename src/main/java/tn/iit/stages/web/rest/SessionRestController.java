package tn.iit.stages.web.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.stages.dto.UtilisateurDto;
import tn.iit.stages.security.Utilisateur;

/** POST /api/connexion et POST /api/deconnexion sont traités par Spring Security (SecuriteApiConfig). */
@RestController
@RequestMapping("/api/moi")
public class SessionRestController {

    // 200 avec l'utilisateur, ou 204 si personne n'est connecté
    @GetMapping
    public ResponseEntity<UtilisateurDto> moi(@AuthenticationPrincipal Utilisateur moi) {
        return moi == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(UtilisateurDto.de(moi));
    }
}
