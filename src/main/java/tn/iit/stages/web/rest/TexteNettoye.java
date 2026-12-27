package tn.iit.stages.web.rest;

import org.springframework.boot.jackson.JacksonComponent;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

/** Comme dans les formulaires SSR : les espaces autour des textes reçus sont retirés et un texte vide devient null. */
@JacksonComponent
public class TexteNettoye extends StdDeserializer<String> {

    public TexteNettoye() {
        super(String.class);
    }

    @Override
    public String deserialize(JsonParser lecteur, DeserializationContext contexte) {
        String texte = lecteur.getValueAsString();
        if (texte == null || texte.isBlank()) {
            return null;
        }
        // Le mot de passe est gardé tel quel, sinon il ne correspondrait plus à la connexion
        return "motDePasse".equals(lecteur.currentName()) ? texte : texte.trim();
    }
}
