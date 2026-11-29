package com.jobtrackr.application;

import com.jobtrackr.application.dto.ApplicationResponse;
import com.jobtrackr.application.dto.CreateApplicationRequest;
import com.jobtrackr.application.dto.StatsResponse;
import com.jobtrackr.application.dto.UpdateApplicationRequest;
import com.jobtrackr.common.ResourceNotFoundException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository repository;

    private SimpleMeterRegistry meterRegistry;
    private ApplicationService service;

    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        service = new ApplicationService(repository, Mappers.getMapper(ApplicationMapper.class), meterRegistry);
    }

    @Test
    void devrait_creer_une_candidature_avec_statut_postule_par_defaut() {
        var request = new CreateApplicationRequest("Boréal Logiciels", "Développeur Java", null, null, LocalDate.now());
        when(repository.save(any(JobApplicationEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse response = service.create(userId, request);

        assertThat(response.status()).isEqualTo(Status.POSTULE);
        assertThat(response.company()).isEqualTo("Boréal Logiciels");
        verify(repository).save(argThat(e -> e.getUserId().equals(userId)));
        assertThat(meterRegistry.get("jobtrackr.applications.created").counter().count()).isEqualTo(1.0);
    }

    @Test
    void devrait_lever_une_exception_si_la_candidature_nappartient_pas_a_lutilisateur() {
        UUID applicationId = UUID.randomUUID();
        when(repository.findByIdAndUserId(applicationId, userId)).thenReturn(Optional.empty());

        var update = new UpdateApplicationRequest(null, null, null, null, Status.ENTRETIEN, null);

        assertThatThrownBy(() -> service.update(userId, applicationId, update))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(applicationId.toString());
        verify(repository, never()).save(any());
    }

    @Test
    void devrait_ne_modifier_que_les_champs_fournis_lors_dune_mise_a_jour_partielle() {
        UUID applicationId = UUID.randomUUID();
        JobApplicationEntity existing = entity(applicationId, "Boréal Logiciels", Status.POSTULE);
        when(repository.findByIdAndUserId(applicationId, userId)).thenReturn(Optional.of(existing));
        when(repository.save(any(JobApplicationEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        var update = new UpdateApplicationRequest(null, null, null, "Entretien mardi", Status.ENTRETIEN, null);
        ApplicationResponse response = service.update(userId, applicationId, update);

        assertThat(response.status()).isEqualTo(Status.ENTRETIEN);
        assertThat(response.company()).isEqualTo("Boréal Logiciels");
        assertThat(response.notes()).isEqualTo("Entretien mardi");
        assertThat(meterRegistry.get("jobtrackr.applications.status.changed").tag("to", "ENTRETIEN").counter().count())
                .isEqualTo(1.0);
    }

    @Test
    void devrait_lister_par_statut_quand_un_filtre_est_fourni() {
        when(repository.findByUserIdAndStatusOrderByAppliedDateDesc(userId, Status.OFFRE))
                .thenReturn(List.of(entity(UUID.randomUUID(), "Maple Fintech Labs", Status.OFFRE)));

        List<ApplicationResponse> result = service.list(userId, Status.OFFRE, null);

        assertThat(result).extracting(ApplicationResponse::company).containsExactly("Maple Fintech Labs");
        verify(repository, never()).findByUserIdOrderByAppliedDateDesc(any());
    }

    @Test
    void devrait_rechercher_par_mot_cle_insensible_a_la_casse() {
        when(repository.search(userId, "%java%")).thenReturn(List.of());

        service.list(userId, null, "  JAVA ");

        verify(repository).search(userId, "%java%");
    }

    @Test
    void devrait_combiner_statut_et_mot_cle() {
        when(repository.searchByStatus(userId, Status.REFUSE, "%sahel%")).thenReturn(List.of());

        service.list(userId, Status.REFUSE, "Sahel");

        verify(repository).searchByStatus(userId, Status.REFUSE, "%sahel%");
    }

    @Test
    void devrait_supprimer_une_candidature_possedee() {
        UUID applicationId = UUID.randomUUID();
        JobApplicationEntity existing = entity(applicationId, "Sahel Pay", Status.POSTULE);
        when(repository.findByIdAndUserId(applicationId, userId)).thenReturn(Optional.of(existing));

        service.delete(userId, applicationId);

        verify(repository).delete(existing);
    }

    @Test
    void devrait_calculer_les_statistiques_par_statut() {
        when(repository.countByUserIdAndStatus(userId, Status.POSTULE)).thenReturn(5L);
        when(repository.countByUserIdAndStatus(userId, Status.ENTRETIEN)).thenReturn(2L);
        when(repository.countByUserIdAndStatus(userId, Status.REFUSE)).thenReturn(1L);
        when(repository.countByUserIdAndStatus(userId, Status.OFFRE)).thenReturn(1L);

        StatsResponse stats = service.stats(userId);

        assertThat(stats).isEqualTo(new StatsResponse(5, 2, 1, 1, 9));
    }

    private JobApplicationEntity entity(UUID id, String company, Status status) {
        return JobApplicationEntity.builder()
                .id(id).userId(userId).company(company).position("Développeur Java")
                .status(status).appliedDate(LocalDate.now()).build();
    }
}
