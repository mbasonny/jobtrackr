package com.jobtrackr.application;

import com.jobtrackr.auth.Role;
import com.jobtrackr.auth.User;
import com.jobtrackr.auth.UserRepository;
import com.jobtrackr.support.PostgresTestcontainersConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests de persistance sur un vrai PostgreSQL (Testcontainers) avec le schéma Flyway. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresTestcontainersConfig.class)
class ApplicationRepositoryIT {

    @Autowired
    private ApplicationRepository repository;
    @Autowired
    private UserRepository userRepository;

    private UUID userA;
    private UUID userB;

    @BeforeEach
    void setUp() {
        userA = newUser("a@example.com");
        userB = newUser("b@example.com");
        save(userA, "Boréal Logiciels", "Développeur Java", Status.POSTULE, LocalDate.of(2026, 1, 10));
        save(userA, "Nordik Assurances", "Développeur Full Stack", Status.ENTRETIEN, LocalDate.of(2026, 1, 20));
        save(userA, "Sahel Pay", "Ingénieur API Java", Status.ENTRETIEN, LocalDate.of(2026, 1, 5));
        save(userB, "Wouri Digital", "Architecte", Status.OFFRE, LocalDate.of(2026, 1, 12));
    }

    @Test
    void devrait_filtrer_par_utilisateur_et_statut_tries_par_date_decroissante() {
        List<JobApplicationEntity> enEntretien = repository.findByUserIdAndStatusOrderByAppliedDateDesc(userA, Status.ENTRETIEN);

        assertThat(enEntretien).extracting(JobApplicationEntity::getCompany)
                .containsExactly("Nordik Assurances", "Sahel Pay");
    }

    @Test
    void devrait_isoler_les_candidatures_par_utilisateur() {
        assertThat(repository.findByUserIdOrderByAppliedDateDesc(userB))
                .extracting(JobApplicationEntity::getCompany).containsExactly("Wouri Digital");
    }

    @Test
    void devrait_rechercher_sur_lentreprise_ou_le_poste() {
        assertThat(repository.search(userA, "%java%")).extracting(JobApplicationEntity::getCompany)
                .containsExactly("Boréal Logiciels", "Sahel Pay");
        assertThat(repository.searchByStatus(userA, Status.ENTRETIEN, "%sahel%")).hasSize(1);
    }

    @Test
    void devrait_compter_par_statut_et_horodater_la_creation() {
        assertThat(repository.countByUserIdAndStatus(userA, Status.ENTRETIEN)).isEqualTo(2);
        assertThat(repository.countByUserIdAndStatus(userA, Status.OFFRE)).isZero();
        assertThat(repository.findByUserIdOrderByAppliedDateDesc(userA))
                .allSatisfy(a -> assertThat(a.getCreatedAt()).isNotNull());
    }

    private UUID newUser(String email) {
        return userRepository.save(User.builder().email(email).fullName("Test").password("hash").role(Role.USER).build()).getId();
    }

    private void save(UUID userId, String company, String position, Status status, LocalDate date) {
        repository.saveAndFlush(JobApplicationEntity.builder()
                .userId(userId).company(company).position(position).status(status).appliedDate(date).build());
    }
}
