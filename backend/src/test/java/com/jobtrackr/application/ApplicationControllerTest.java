package com.jobtrackr.application;

import com.jobtrackr.application.dto.ApplicationResponse;
import com.jobtrackr.application.dto.StatsResponse;
import com.jobtrackr.auth.Role;
import com.jobtrackr.auth.User;
import com.jobtrackr.auth.security.CustomUserDetails;
import com.jobtrackr.auth.security.CustomUserDetailsService;
import com.jobtrackr.auth.security.JwtAuthFilter;
import com.jobtrackr.auth.security.SecurityConfig;
import com.jobtrackr.auth.service.JwtService;
import com.jobtrackr.common.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Tests de la couche web : routage, validation, sécurité et format des erreurs (service simulé). */
@WebMvcTest(ApplicationController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
class ApplicationControllerTest {

    private static final UUID USER_ID = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService service;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private static RequestPostProcessor demoUser() {
        User u = User.builder().id(USER_ID).email("awa@example.com").fullName("Awa Nguema")
                .password("x").role(Role.USER).build();
        return user(new CustomUserDetails(u));
    }

    @Test
    void devrait_refuser_sans_authentification_avec_401_json() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        verifyNoInteractions(service);
    }

    @Test
    void devrait_lister_les_candidatures_filtrees_par_statut() throws Exception {
        when(service.list(USER_ID, Status.ENTRETIEN, null)).thenReturn(List.of(response("Boréal Logiciels", Status.ENTRETIEN)));

        mockMvc.perform(get("/api/applications").param("status", "ENTRETIEN").with(demoUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].company").value("Boréal Logiciels"))
                .andExpect(jsonPath("$[0].status").value("ENTRETIEN"));
    }

    @Test
    void devrait_rejeter_un_statut_inconnu() throws Exception {
        mockMvc.perform(get("/api/applications").param("status", "EMBAUCHE").with(demoUser()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Valeur invalide pour le paramètre 'status'"));
    }

    @Test
    void devrait_creer_une_candidature_et_repondre_201() throws Exception {
        when(service.create(eq(USER_ID), any())).thenReturn(response("Sahel Pay", Status.POSTULE));

        mockMvc.perform(post("/api/applications").with(demoUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company":"Sahel Pay","position":"Ingénieur API","appliedDate":"2026-01-15"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("POSTULE"));
    }

    @Test
    void devrait_renvoyer_les_erreurs_de_validation_par_champ() throws Exception {
        mockMvc.perform(post("/api/applications").with(demoUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"company":"","position":"Dev","url":"ftp://x","appliedDate":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.company").exists())
                .andExpect(jsonPath("$.fieldErrors.url").exists())
                .andExpect(jsonPath("$.fieldErrors.appliedDate").exists());
        verifyNoInteractions(service);
    }

    @Test
    void devrait_renvoyer_404_pour_une_candidature_introuvable() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.update(eq(USER_ID), eq(id), any())).thenThrow(new ResourceNotFoundException("Candidature introuvable : " + id));

        mockMvc.perform(put("/api/applications/{id}", id).with(demoUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"OFFRE\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Candidature introuvable : " + id));
    }

    @Test
    void devrait_supprimer_et_repondre_204() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(delete("/api/applications/{id}", id).with(demoUser()))
                .andExpect(status().isNoContent());
        verify(service).delete(USER_ID, id);
    }

    @Test
    void devrait_exposer_les_statistiques_du_tableau_de_bord() throws Exception {
        when(service.stats(USER_ID)).thenReturn(new StatsResponse(4, 3, 2, 1, 10));

        mockMvc.perform(get("/api/applications/stats").with(demoUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(10))
                .andExpect(jsonPath("$.offre").value(1));
    }

    private static ApplicationResponse response(String company, Status status) {
        return new ApplicationResponse(UUID.randomUUID(), company, "Développeur Java", null, null,
                status, LocalDate.of(2026, 1, 15), null, null);
    }
}
