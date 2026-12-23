package tn.iit.stages.web.mvc;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.stages.security.Utilisateur;

@Controller
public class AccueilController {

    // Chaque rôle arrive dans son espace après la connexion
    @GetMapping("/")
    public String accueil(@AuthenticationPrincipal Utilisateur moi) {
        return switch (moi.getRole()) {
            case ADMIN -> "redirect:/admin";
            case ENSEIGNANT -> "redirect:/enseignant";
            case ETUDIANT -> "redirect:/etudiant";
        };
    }

    @GetMapping("/connexion")
    public String connexion(@AuthenticationPrincipal Utilisateur moi) {
        return moi == null ? "connexion" : "redirect:/";
    }
}
