package tn.iit.stages.config;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/** Affiche l'interface Angular, construite par « npm run build » dans static/app, à l'adresse /app/. */
@Configuration
public class AngularConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry vues) {
        vues.addRedirectViewController("/app", "/app/");
        vues.addViewController("/app/").setViewName("forward:/app/index.html");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry fichiers) {
        fichiers.addResourceHandler("/app/**")
                .addResourceLocations("classpath:/static/app/")
                // Le navigateur vérifie toujours s'il existe une nouvelle version
                .setCacheControl(CacheControl.noCache())
                .resourceChain(true)
                .addResolver(new PagesAngular());
    }

    /**
     * /app/admin/stages n'est pas un fichier : c'est une page dessinée par Angular dans le navigateur.
     * Quand on l'ouvre directement ou qu'on actualise, il faut donc répondre avec index.html.
     */
    private static class PagesAngular extends PathResourceResolver {

        @Override
        protected Resource getResource(String chemin, Resource dossier) throws IOException {
            Resource fichier = super.getResource(chemin, dossier);
            boolean page = !chemin.contains(".");
            return fichier == null && page ? super.getResource("index.html", dossier) : fichier;
        }
    }
}
