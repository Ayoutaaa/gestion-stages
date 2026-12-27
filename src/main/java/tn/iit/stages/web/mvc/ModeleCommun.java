package tn.iit.stages.web.mvc;

import java.beans.PropertyEditorSupport;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;

import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.security.Utilisateur;

/** Ce qui est commun à toutes les pages SSR. L'API REST n'est pas concernée. */
@ControllerAdvice(basePackages = "tn.iit.stages.web.mvc")
public class ModeleCommun {

    // L'utilisateur connecté, disponible dans toutes les pages sous le nom « moi »
    @ModelAttribute("moi")
    Utilisateur moi(@AuthenticationPrincipal Utilisateur utilisateur) {
        return utilisateur;
    }

    // Dans les formulaires, un champ laissé vide devient NULL et les espaces autour des valeurs sont retirés
    @InitBinder({"form", "etapeForm", "reunionForm", "observationForm", "demandeForm", "motif"})
    void nettoyerLesTextes(WebDataBinder lieur) {
        lieur.registerCustomEditor(String.class, new StringTrimmerEditor(true));
        // Sauf le mot de passe : il est gardé tel quel, sinon il ne correspondrait plus à la connexion
        lieur.registerCustomEditor(String.class, "motDePasse", new PropertyEditorSupport() {
            @Override
            public void setAsText(String texte) {
                setValue(texte == null || texte.isBlank() ? null : texte);
            }
        });
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String introuvable(Model model) {
        model.addAttribute("status", 404);
        return "error";
    }
}
