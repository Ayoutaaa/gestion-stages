package tn.iit.stages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

/**
 * Les règles de l'API REST. Une page SSR redirige vers la connexion ; l'API répond par un code HTTP
 * (401 : pas connecté, 403 : pas le droit) et c'est Angular qui décide quoi afficher.
 */
@Configuration
public class SecuriteApiConfig {

    // @Order(1) : ces règles passent avant celles des pages, mais seulement pour /api
    @Bean
    @Order(1)
    SecurityFilterChain filtresApi(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/api/**")
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/api/moi").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/enseignant/**").hasRole("ENSEIGNANT")
                        .requestMatchers("/api/etudiant/**").hasRole("ETUDIANT")
                        .anyRequest().authenticated())
                // Le jeton anti-CSRF voyage dans un cookie qu'Angular recopie tout seul dans ses requêtes
                .csrf(CsrfConfigurer::spa)
                .formLogin(formulaire -> formulaire
                        .loginProcessingUrl("/api/connexion")
                        .usernameParameter("email")
                        .passwordParameter("motDePasse")
                        .successHandler((requete, reponse, qui) -> reponse.setStatus(HttpStatus.NO_CONTENT.value()))
                        .failureHandler((requete, reponse, erreur) -> reponse.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .logout(deconnexion -> deconnexion
                        .logoutUrl("/api/deconnexion")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(erreurs -> erreurs
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .requestCache(RequestCacheConfigurer::disable)
                .build();
    }
}
