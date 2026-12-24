package tn.iit.stages.config;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tn.iit.stages.service.CompteService;
import tn.iit.stages.web.rest.SessionRestController;

/** L'interface Angular construite est bien servie à l'adresse /app/, même quand on actualise une page. */
@WebMvcTest(SessionRestController.class)
@Import({SecuriteConfig.class, SecuriteApiConfig.class})
class AngularTests {

    @Autowired
    private MockMvc mvc;
    @MockitoBean
    private CompteService compteService;

    @Test
    void lAdresseAppOuvreAngular() throws Exception {
        mvc.perform(get("/app")).andExpect(redirectedUrl("/app/"));
        mvc.perform(get("/app/")).andExpect(forwardedUrl("/app/index.html"));
        mvc.perform(get("/app/index.html")).andExpect(content().string(containsString("<app-root>")));
    }

    @Test
    void actualiserUnePageAngularFonctionne() throws Exception {
        mvc.perform(get("/app/admin/stages/3/modifier"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<app-root>")));
    }

    @Test
    void unFichierAbsentRepond404() throws Exception {
        mvc.perform(get("/app/absent.js")).andExpect(status().isNotFound());
    }
}
