package com.jobtrackr.demo;

import com.jobtrackr.application.ApplicationRepository;
import com.jobtrackr.application.JobApplicationEntity;
import com.jobtrackr.application.Status;
import com.jobtrackr.auth.Role;
import com.jobtrackr.auth.User;
import com.jobtrackr.auth.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Crée un compte de démonstration et des candidatures fictives au démarrage.
 * Activé uniquement si {@code jobtrackr.demo.seed=true} (profil dev, docker compose) ; idempotent.
 * Toutes les entreprises et personnes sont fictives.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "jobtrackr.demo.seed", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;
    private final Clock clock;

    public DemoDataSeeder(UserRepository userRepository,
                          ApplicationRepository applicationRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${jobtrackr.demo.email:demo@jobtrackr.dev}") String email,
                          @Value("${jobtrackr.demo.password:Demo1234!}") String password) {
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
        this.clock = Clock.systemDefaultZone();
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail(email)) {
            log.info("Compte de démonstration déjà présent ({}), aucune donnée ajoutée", email);
            return;
        }
        User demo = userRepository.save(User.builder()
                .email(email)
                .fullName("Awa Nguema")
                .password(passwordEncoder.encode(password))
                .role(Role.USER)
                .build());

        LocalDate today = LocalDate.now(clock);
        List<JobApplicationEntity> samples = List.of(
                sample(demo, "Maple Fintech Labs", "Lead développeur Spring Boot", Status.OFFRE, today.minusDays(34),
                        "Offre reçue : 3 entretiens (RH, technique, architecture). Réponse attendue vendredi."),
                sample(demo, "Boréal Logiciels", "Développeur Java senior", Status.ENTRETIEN, today.minusDays(12),
                        "Entretien technique prévu : revue de code + système de réservation à concevoir."),
                sample(demo, "Nordik Assurances Numériques", "Développeur backend Java 21", Status.ENTRETIEN, today.minusDays(9),
                        "Premier appel RH concluant. Stack : Spring Boot 4, Kafka, PostgreSQL."),
                sample(demo, "Québec Mobilité Numérique", "Analyste-développeur full stack", Status.ENTRETIEN, today.minusDays(6),
                        "Mise en situation Angular à rendre sous 5 jours."),
                sample(demo, "Wouri Digital", "Architecte logiciel (télétravail, Douala)", Status.POSTULE, today.minusDays(4),
                        "Candidature envoyée via le site carrières, recommandation d'un ancien collègue."),
                sample(demo, "Sahel Pay", "Ingénieur API paiements mobiles", Status.POSTULE, today.minusDays(3),
                        "Intégrations Mobile Money, forte charge transactionnelle."),
                sample(demo, "Kribi Cloud Services", "Ingénieur DevOps AWS", Status.POSTULE, today.minusDays(2),
                        "Certification AWS Developer Associate demandée."),
                sample(demo, "Laurentides Data", "Ingénieur logiciel données", Status.POSTULE, today.minusDays(1), null),
                sample(demo, "Atelier Pixel Plateau", "Développeur Angular", Status.POSTULE, today, null),
                sample(demo, "Saint-Laurent Analytique", "Développeur full stack Angular / Java", Status.REFUSE, today.minusDays(27),
                        "Profil retenu pour un futur poste plus senior."),
                sample(demo, "Mont-Royal Santé Techno", "Développeur Java / Kotlin", Status.REFUSE, today.minusDays(21),
                        "Poste finalement pourvu en interne."),
                sample(demo, "Yaoundé Agritech", "Développeur Spring Boot", Status.REFUSE, today.minusDays(18), null)
        );
        applicationRepository.saveAll(samples);
        log.info("Compte de démonstration créé : {} ({} candidatures fictives)", email, samples.size());
    }

    private static JobApplicationEntity sample(User owner, String company, String position, Status status,
                                               LocalDate appliedDate, String notes) {
        String slug = Normalizer.normalize(company, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        return JobApplicationEntity.builder()
                .userId(owner.getId())
                .company(company)
                .position(position)
                .status(status)
                .appliedDate(appliedDate)
                .url("https://careers.example.com/" + slug)
                .notes(notes)
                .build();
    }
}
