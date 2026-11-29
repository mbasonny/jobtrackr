package com.jobtrackr;

import com.jayway.jsonpath.JsonPath;
import com.jobtrackr.support.PostgresTestcontainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Test de bout en bout de l'API (contexte Spring complet, migrations Flyway, PostgreSQL Testcontainers) :
 * inscription, connexion, CRUD, filtre, statistiques et isolation entre utilisateurs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PostgresTestcontainersConfig.class)
class JobtrackrApiIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void devrait_refuser_lacces_a_une_route_protegee_sans_jeton_ou_avec_un_jeton_invalide() throws Exception {
        mockMvc.perform(get("/api/applications")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/applications").header("Authorization", "Bearer pas.un.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devrait_derouler_le_parcours_complet_dune_candidature() throws Exception {
        String token = register("Awa Nguema", "awa.flow@example.com");

        // la connexion renvoie le nom complet (jamais le mot de passe)
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"awa.flow@example.com","password":"MotDePasse123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Awa Nguema"));

        mockMvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("awa.flow@example.com"));

        String created = mockMvc.perform(post("/api/applications").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company":"Boréal Logiciels","position":"Développeur Java","appliedDate":"2026-01-15",
                                 "url":"https://careers.example.com/boreal"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("POSTULE"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(created, "$.id");

        mockMvc.perform(post("/api/applications").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company":"Sahel Pay","position":"Ingénieur API","appliedDate":"2026-01-10"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/applications/{id}", id).header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ENTRETIEN\",\"notes\":\"Entretien technique mardi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTRETIEN"))
                .andExpect(jsonPath("$.company").value("Boréal Logiciels"))
                .andExpect(jsonPath("$.updatedAt").exists());

        mockMvc.perform(get("/api/applications").param("status", "ENTRETIEN").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].notes").value("Entretien technique mardi"));

        mockMvc.perform(get("/api/applications").param("q", "sahel").header("Authorization", bearer(token)))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].company").value("Sahel Pay"));

        mockMvc.perform(get("/api/applications/stats").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.entretien").value(1))
                .andExpect(jsonPath("$.postule").value(1));

        // un autre utilisateur ne voit ni ne peut modifier cette candidature
        String other = register("Jean Tremblay", "jean.flow@example.com");
        mockMvc.perform(get("/api/applications/{id}", id).header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/applications/{id}", id).header("Authorization", bearer(other)))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/applications/{id}", id).header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/applications/{id}", id).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void devrait_refuser_une_double_inscription() throws Exception {
        register("Kevin Mbarga", "kevin.dup@example.com");
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Kevin Mbarga","email":"KEVIN.dup@example.com","password":"MotDePasse123"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void devrait_exposer_la_sante_et_la_documentation_openapi() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("JobTrackr API"));
    }

    private String register(String fullName, String email) throws Exception {
        String body = mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"%s","email":"%s","password":"MotDePasse123"}
                                """.formatted(fullName, email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
