package com.jobtrackr.auth;

import com.jobtrackr.auth.controller.AuthController;
import com.jobtrackr.auth.dto.AuthResponse;
import com.jobtrackr.auth.security.CustomUserDetailsService;
import com.jobtrackr.auth.security.JwtAuthFilter;
import com.jobtrackr.auth.security.SecurityConfig;
import com.jobtrackr.auth.service.AuthService;
import com.jobtrackr.auth.service.JwtService;
import com.jobtrackr.common.EmailAlreadyUsedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    @Test
    void devrait_inscrire_un_utilisateur_et_renvoyer_un_jeton() throws Exception {
        when(authService.register(any())).thenReturn(new AuthResponse("jwt", "awa@example.com", "Awa Nguema", 3600000));

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Awa Nguema","email":"awa@example.com","password":"MotDePasse123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt"))
                .andExpect(jsonPath("$.fullName").value("Awa Nguema"));
    }

    @Test
    void devrait_valider_le_formulaire_dinscription() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"","email":"pas-un-courriel","password":"court"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").value("Adresse courriel invalide"))
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void devrait_renvoyer_409_si_le_courriel_existe_deja() throws Exception {
        when(authService.register(any())).thenThrow(new EmailAlreadyUsedException("awa@example.com"));

        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Awa Nguema","email":"awa@example.com","password":"MotDePasse123"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void devrait_renvoyer_401_pour_des_identifiants_invalides() throws Exception {
        when(authService.login(any())).thenThrow(new BadCredentialsException("bad"));

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"awa@example.com","password":"mauvais"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Courriel ou mot de passe invalide"));
    }

    @Test
    void devrait_renvoyer_400_pour_un_json_mal_forme() throws Exception {
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest());
    }
}
