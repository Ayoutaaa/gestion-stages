package tn.iit.stages.web.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import tn.iit.stages.config.SecuriteConfig;
import tn.iit.stages.config.WebConfig;
import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;
import tn.iit.stages.web.rest.FicheStage;

/** Pages et droits d'accès, avec des services simulés : aucune base de données n'est nécessaire. */
@WebMvcTest
@Import({SecuriteConfig.class, WebConfig.class, FicheStage.class})
class PagesTests {

    private static final Utilisateur ADMIN = utilisateur(Role.ADMIN, null);
    private static final Utilisateur ENCADRANT = utilisateur(Role.ENSEIGNANT, 1L);
    private static final Utilisateur AUTRE_ENSEIGNANT = utilisateur(Role.ENSEIGNANT, 2L);
    private static final Utilisateur ETUDIANT = utilisateur(Role.ETUDIANT, 5L);

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private CompteService compteService;
    @MockitoBean
    private EtudiantService etudiantService;
    @MockitoBean
    private EnseignantService enseignantService;
    @MockitoBean
    private EntrepriseService entrepriseService;
    @MockitoBean
    private StageService stageService;
    @MockitoBean
    private SuiviService suiviService;
    @MockitoBean
    private DemandeService demandeService;

    private static Utilisateur utilisateur(Role role, Long personneId) {
        return new Utilisateur(new Compte("test@exemple.tn", "secret", role, personneId), "Test");
    }

    @BeforeEach
    void preparerUnStage() {
        Enseignant encadrant = new Enseignant("Trabelsi", "Sami", "sami@exemple.tn", "Génie logiciel");
        ReflectionTestUtils.setField(encadrant, "id", 1L);
        Etudiant etudiant = new Etudiant("E001", "Ben Ali", "Lina", "lina@exemple.tn", "Informatique");
        ReflectionTestUtils.setField(etudiant, "id", 5L);
        etudiant.setEncadrant(encadrant);
        Stage stage = new Stage("Application web", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31),
                etudiant, new Entreprise("Exemple Tech", "Informatique", "Sfax"));
        ReflectionTestUtils.setField(stage, "id", 10L);
        Etape etape = new Etape("Analyse", 1, LocalDate.of(2027, 2, 28));
        ReflectionTestUtils.setField(etape, "id", 100L);

        when(stageService.trouver(10L)).thenReturn(stage);
        when(stageService.trouverParEtudiant(5L)).thenReturn(stage);
        when(etudiantService.trouver(5L)).thenReturn(etudiant);
        when(suiviService.listerEtapes(10L)).thenReturn(List.of(etape));
        when(suiviService.declarerAvancement(anyLong(), anyInt())).thenReturn(etape);
    }

    @Test
    void unVisiteurEstEnvoyeVersLaConnexion() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/connexion")).andExpect(status().isOk());
    }

    @Test
    void chaqueRoleArriveDansSonEspace() throws Exception {
        mvc.perform(get("/").with(user(ADMIN))).andExpect(redirectedUrl("/admin"));
        mvc.perform(get("/").with(user(ENCADRANT))).andExpect(redirectedUrl("/enseignant"));
        mvc.perform(get("/").with(user(ETUDIANT))).andExpect(redirectedUrl("/etudiant"));
    }

    @Test
    void unRoleNOuvrePasLEspaceDUnAutre() throws Exception {
        mvc.perform(get("/admin/etudiants").with(user(ETUDIANT))).andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user(ENCADRANT))).andExpect(status().isForbidden());
        mvc.perform(get("/enseignant").with(user(ETUDIANT))).andExpect(status().isForbidden());
    }

    @Test
    void seulLEncadrantOuvreLaFicheDeSonEtudiant() throws Exception {
        mvc.perform(get("/enseignant/stages/10").with(user(ENCADRANT)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lina Ben Ali")));
        mvc.perform(get("/enseignant/stages/10").with(user(AUTRE_ENSEIGNANT))).andExpect(status().isNotFound());
    }

    @Test
    void lEtudiantDeclareSeulementSesPropresEtapes() throws Exception {
        mvc.perform(post("/etudiant/avancement/100").param("pourcentage", "50").with(user(ETUDIANT)).with(csrf()))
                .andExpect(redirectedUrl("/etudiant/avancement"));
        verify(suiviService).declarerAvancement(100L, 50);

        mvc.perform(post("/etudiant/avancement/999").param("pourcentage", "50").with(user(ETUDIANT)).with(csrf()))
                .andExpect(status().isNotFound());
        verify(suiviService, never()).declarerAvancement(999L, 50);
    }

    @Test
    void unLienDangereuxEstRefuse() throws Exception {
        mvc.perform(post("/etudiant/livrables").param("titre", "Rapport").param("lien", "javascript:alert(1)")
                        .with(user(ETUDIANT)).with(csrf()))
                .andExpect(view().name("etudiant/livrables"))
                .andExpect(model().attributeHasFieldErrors("form", "lien"));
        verify(suiviService, never()).deposerLivrable(anyLong(), any());
    }

    @Test
    void unFormulaireIncompletMontreSesErreurs() throws Exception {
        mvc.perform(post("/admin/etudiants/nouveau").param("nom", " ").with(user(ADMIN)).with(csrf()))
                .andExpect(view().name("admin/etudiant-form"))
                .andExpect(model().attributeHasFieldErrors("form", "nom", "prenom", "matricule", "motDePasse"))
                .andExpect(content().string(containsString("Écrivez le nom")));
        verify(compteService, never()).inscrireEtudiant(any(), any());
    }

    @Test
    void unEnseignantNeChangePasLeStageDUnAutreEtNAnnuleRien() throws Exception {
        mvc.perform(post("/enseignant/stages/10/statut").param("statut", "DEMARRE")
                .with(user(AUTRE_ENSEIGNANT)).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post("/enseignant/stages/10/rejeter")
                .with(user(AUTRE_ENSEIGNANT)).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post("/enseignant/stages/10/statut").param("statut", "ANNULE")
                .with(user(ENCADRANT)).with(csrf())).andExpect(redirectedUrl("/enseignant/stages/10"));
        verify(stageService, never()).changerStatut(anyLong(), any());

        mvc.perform(post("/enseignant/stages/10/statut").param("statut", "DEMARRE")
                .with(user(ENCADRANT)).with(csrf())).andExpect(redirectedUrl("/enseignant/stages/10"));
        verify(stageService).changerStatut(10L, StatutStage.DEMARRE);
    }

    @Test
    void uneDemandeSansEnseignantEstRefusee() throws Exception {
        mvc.perform(get("/etudiant/encadrement").with(user(ETUDIANT)))
                .andExpect(status().isOk()).andExpect(content().string(containsString("Sami Trabelsi")));
        mvc.perform(post("/etudiant/encadrement").param("message", "Bonjour").with(user(ETUDIANT)).with(csrf()))
                .andExpect(view().name("etudiant/encadrement"))
                .andExpect(model().attributeHasFieldErrors("demandeForm", "enseignantId"));
        verify(demandeService, never()).envoyer(anyLong(), any(), any());
    }
}
