package tn.iit.stages.web.rest;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import tn.iit.stages.config.SecuriteApiConfig;
import tn.iit.stages.config.SecuriteConfig;
import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.Etape;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Role;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.exception.RegleMetierException;
import tn.iit.stages.exception.RessourceIntrouvableException;
import tn.iit.stages.security.Utilisateur;
import tn.iit.stages.service.CompteService;
import tn.iit.stages.service.DemandeService;
import tn.iit.stages.service.EnseignantService;
import tn.iit.stages.service.EntrepriseService;
import tn.iit.stages.service.EtudiantService;
import tn.iit.stages.service.StageService;
import tn.iit.stages.service.SuiviService;

/** L'API REST : droits d'accès, format JSON et codes d'erreur, avec des services simulés. */
@WebMvcTest
@Import({SecuriteConfig.class, SecuriteApiConfig.class, FicheStage.class})
class ApiTests {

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
        when(etudiantService.lister()).thenReturn(List.of(etudiant));
        when(suiviService.listerEtapes(10L)).thenReturn(List.of(etape));
        when(suiviService.declarerAvancement(anyLong(), anyInt())).thenReturn(etape);
    }

    // ----- Connexion et droits -----

    @Test
    void unVisiteurRecoit401EtPasUneRedirection() throws Exception {
        mvc.perform(get("/api/admin/etudiants")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/moi")).andExpect(status().isNoContent());
        mvc.perform(post("/api/connexion").param("email", "x@exemple.tn").param("motDePasse", "faux").with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lUtilisateurConnecteSeVoitSansSonMotDePasse() throws Exception {
        mvc.perform(get("/api/moi").with(user(ETUDIANT)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ETUDIANT"))
                .andExpect(content().string(not(containsString("secret"))));
    }

    @Test
    void chaqueRoleAUniquementSaPartieDeLApi() throws Exception {
        mvc.perform(get("/api/admin/etudiants").with(user(ADMIN))).andExpect(status().isOk());
        mvc.perform(get("/api/admin/etudiants").with(user(ETUDIANT))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/etudiants").with(user(ENCADRANT))).andExpect(status().isForbidden());
        mvc.perform(get("/api/enseignant").with(user(ETUDIANT))).andExpect(status().isForbidden());
        mvc.perform(get("/api/etudiant/stage").with(user(ENCADRANT))).andExpect(status().isForbidden());
    }

    @Test
    void uneEcritureSansJetonCsrfEstRefusee() throws Exception {
        mvc.perform(post("/api/admin/entreprises").with(user(ADMIN))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Olea\"}"))
                .andExpect(status().isForbidden());
        verify(entrepriseService, never()).creer(any());
    }

    // ----- Format JSON et erreurs -----

    @Test
    void uneEntrepriseEstCreeeAvecDesTextesNettoyes() throws Exception {
        when(entrepriseService.creer(any())).thenAnswer(appel -> appel.getArgument(0));
        mvc.perform(post("/api/admin/entreprises").with(user(ADMIN)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"  Olea \",\"email\":\"\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Olea"));
        verify(entrepriseService).creer(argThat(entreprise -> entreprise.getEmail() == null));
    }

    @Test
    void uneSaisieInvalideDonneUnMessageParChamp() throws Exception {
        mvc.perform(post("/api/admin/etudiants").with(user(ADMIN)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\" \",\"email\":\"faux\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.nom").value("Écrivez le nom"))
                .andExpect(jsonPath("$.erreurs.email").exists())
                .andExpect(jsonPath("$.erreurs.motDePasse").exists());
        verify(compteService, never()).inscrireEtudiant(any(), any());
    }

    @Test
    void leMotDePasseEstFacultatifEnModification() throws Exception {
        when(etudiantService.trouver(5L)).thenReturn(
                new Etudiant("E001", "Ben Ali", "Lina", "lina@exemple.tn", null));
        mvc.perform(put("/api/admin/etudiants/5").with(user(ADMIN)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"matricule":"E001","nom":"Ben Ali","prenom":"Lina","email":"lina@exemple.tn","motDePasse":""}
                                """))
                .andExpect(status().isOk());
        verify(compteService).modifierEtudiant(eq(5L), any(), eq(null));
    }

    @Test
    void uneRegleMetierDonne409AvecSonMessage() throws Exception {
        when(stageService.changerStatut(10L, StatutStage.SOUTENU)).thenThrow(new RegleMetierException("Trop tôt"));
        mvc.perform(put("/api/admin/stages/10/statut").with(user(ADMIN)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"SOUTENU\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Trop tôt"));
    }

    @Test
    void unJsonIllisibleDonne400() throws Exception {
        mvc.perform(put("/api/admin/stages/10/statut").with(user(ADMIN)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"INCONNU\"}"))
                .andExpect(status().isBadRequest());
    }

    // ----- Chacun chez soi -----

    @Test
    void seulLEncadrantOuvreLeStageDeSonEtudiant() throws Exception {
        mvc.perform(get("/api/enseignant/stages/10").with(user(ENCADRANT)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etudiant.nomComplet").value("Lina Ben Ali"))
                .andExpect(jsonPath("$.etapes[0].titre").value("Analyse"));
        mvc.perform(get("/api/enseignant/stages/10").with(user(AUTRE_ENSEIGNANT))).andExpect(status().isNotFound());
        mvc.perform(put("/api/enseignant/stages/10/statut").with(user(AUTRE_ENSEIGNANT)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"DEMARRE\"}"))
                .andExpect(status().isNotFound());
        verify(stageService, never()).changerStatut(anyLong(), any());
    }

    @Test
    void unEnseignantNAnnulePasUnStage() throws Exception {
        mvc.perform(put("/api/enseignant/stages/10/statut").with(user(ENCADRANT)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"ANNULE\"}"))
                .andExpect(status().isConflict());
        verify(stageService, never()).changerStatut(anyLong(), any());
    }

    @Test
    void unEtudiantSansStageRecoitUneReponseVide() throws Exception {
        mvc.perform(get("/api/etudiant/stage").with(user(ETUDIANT))).andExpect(status().isOk());
        when(stageService.trouverParEtudiant(5L)).thenThrow(new RessourceIntrouvableException("Pas de stage"));
        mvc.perform(get("/api/etudiant/stage").with(user(ETUDIANT))).andExpect(status().isNoContent());
    }

    @Test
    void lEtudiantDeclareSeulementSesPropresEtapes() throws Exception {
        mvc.perform(put("/api/etudiant/etapes/100/avancement").with(user(ETUDIANT)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pourcentage\":50}"))
                .andExpect(status().isOk());
        verify(suiviService).declarerAvancement(100L, 50);
        mvc.perform(put("/api/etudiant/etapes/999/avancement").with(user(ETUDIANT)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"pourcentage\":50}"))
                .andExpect(status().isNotFound());
        verify(suiviService, never()).declarerAvancement(999L, 50);
    }

    @Test
    void unLienDangereuxEstRefuse() throws Exception {
        mvc.perform(post("/api/etudiant/livrables").with(user(ETUDIANT)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Rapport\",\"lien\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs.lien").exists());
        verify(suiviService, never()).deposerLivrable(anyLong(), any());
    }
}
