package tn.iit.stages.web.rest;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;

/**
 * Transforme les exceptions des services en réponses JSON avec le bon code HTTP.
 * Le format ProblemDetail est une norme (RFC 9457) : le message à afficher est dans « detail ».
 */
@RestControllerAdvice(basePackages = "tn.iit.stages.web.rest")
public class ErreursApi {

    @ExceptionHandler(RessourceIntrouvableException.class)
    ProblemDetail introuvable(RessourceIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegleMetierException.class)
    ProblemDetail regleMetier(RegleMetierException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // « erreurs » donne un message par champ : Angular l'affiche sous le bon champ du formulaire
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail saisieInvalide(MethodArgumentNotValidException e) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        e.getFieldErrors().forEach(erreur -> erreurs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage()));
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Corrigez les champs signalés");
        probleme.setProperty("erreurs", erreurs);
        return probleme;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail jsonIllisible() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Les données envoyées ne sont pas valides");
    }
}
