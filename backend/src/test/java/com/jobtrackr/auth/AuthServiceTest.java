package com.jobtrackr.auth;

import com.jobtrackr.auth.dto.AuthResponse;
import com.jobtrackr.auth.dto.LoginRequest;
import com.jobtrackr.auth.dto.RegisterRequest;
import com.jobtrackr.auth.service.AuthService;
import com.jobtrackr.auth.service.JwtService;
import com.jobtrackr.common.EmailAlreadyUsedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @InjectMocks
    private AuthService authService;

    @Test
    void devrait_inscrire_avec_mot_de_passe_hache_et_courriel_normalise() {
        when(userRepository.existsByEmail("awa@example.com")).thenReturn(false);
        when(passwordEncoder.encode("MotDePasse123")).thenReturn("hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(jwtService.generateToken(any())).thenReturn("jwt");

        AuthResponse response = authService.register(new RegisterRequest(" Awa Nguema ", " Awa@Example.com", "MotDePasse123"));

        assertThat(response.token()).isEqualTo("jwt");
        assertThat(response.email()).isEqualTo("awa@example.com");
        assertThat(response.fullName()).isEqualTo("Awa Nguema");
        verify(userRepository).save(argThat(u -> u.getPassword().equals("hash") && u.getRole() == Role.USER));
    }

    @Test
    void devrait_refuser_un_courriel_deja_utilise() {
        when(userRepository.existsByEmail("awa@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("Awa", "awa@example.com", "MotDePasse123")))
                .isInstanceOf(EmailAlreadyUsedException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void devrait_connecter_et_renvoyer_le_nom_complet_jamais_le_mot_de_passe() {
        User user = User.builder().id(UUID.randomUUID()).email("awa@example.com").fullName("Awa Nguema")
                .password("hash").role(Role.USER).build();
        when(userRepository.findByEmail("awa@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any())).thenReturn("jwt");

        AuthResponse response = authService.login(new LoginRequest("AWA@example.com", "MotDePasse123"));

        verify(authenticationManager).authenticate(new UsernamePasswordAuthenticationToken("awa@example.com", "MotDePasse123"));
        assertThat(response.fullName()).isEqualTo("Awa Nguema");
        assertThat(response.toString()).doesNotContain("MotDePasse123");
    }

    @Test
    void devrait_propager_lechec_dauthentification() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThatThrownBy(() -> authService.login(new LoginRequest("awa@example.com", "faux")))
                .isInstanceOf(BadCredentialsException.class);
        verifyNoInteractions(jwtService);
    }
}
