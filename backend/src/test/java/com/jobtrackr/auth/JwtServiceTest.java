package com.jobtrackr.auth;

import com.jobtrackr.auth.security.CustomUserDetails;
import com.jobtrackr.auth.service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("unit-test-secret-key-with-at-least-32-bytes!".getBytes());

    private final CustomUserDetails awa = new CustomUserDetails(User.builder()
            .id(UUID.randomUUID()).email("awa@example.com").fullName("Awa").password("x").role(Role.USER).build());

    @Test
    void devrait_generer_un_jeton_valide_pour_son_proprietaire() {
        JwtService service = new JwtService(SECRET, 60_000);

        String token = service.generateToken(awa);

        assertThat(service.extractUsername(token)).isEqualTo("awa@example.com");
        assertThat(service.isTokenValid(token, awa)).isTrue();
    }

    @Test
    void devrait_rejeter_un_jeton_signe_avec_une_autre_cle() {
        String other = Base64.getEncoder().encodeToString("another-secret-key-with-at-least-32-bytes!!".getBytes());
        String token = new JwtService(other, 60_000).generateToken(awa);

        assertThatThrownBy(() -> new JwtService(SECRET, 60_000).extractUsername(token))
                .isInstanceOf(SignatureException.class);
    }

    @Test
    void devrait_rejeter_un_jeton_expire() {
        JwtService service = new JwtService(SECRET, -1_000);
        String token = service.generateToken(awa);

        assertThatThrownBy(() -> service.isTokenValid(token, awa)).isInstanceOf(ExpiredJwtException.class);
    }
}
