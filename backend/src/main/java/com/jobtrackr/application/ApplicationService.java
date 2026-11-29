package com.jobtrackr.application;

import com.jobtrackr.application.dto.ApplicationResponse;
import com.jobtrackr.application.dto.CreateApplicationRequest;
import com.jobtrackr.application.dto.StatsResponse;
import com.jobtrackr.application.dto.UpdateApplicationRequest;
import com.jobtrackr.common.ResourceNotFoundException;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    private final ApplicationRepository repository;
    private final ApplicationMapper mapper;
    private final MeterRegistry meterRegistry;
    private final Counter createdCounter;

    public ApplicationService(ApplicationRepository repository, ApplicationMapper mapper, MeterRegistry meterRegistry) {
        this.repository = repository;
        this.mapper = mapper;
        this.meterRegistry = meterRegistry;
        this.createdCounter = Counter.builder("jobtrackr.applications.created")
                .description("Nombre de candidatures créées")
                .register(meterRegistry);
    }

    @Transactional
    public ApplicationResponse create(UUID userId, CreateApplicationRequest request) {
        JobApplicationEntity entity = mapper.toEntity(request, userId);
        ApplicationResponse response = mapper.toResponse(repository.save(entity));
        createdCounter.increment();
        return response;
    }

    public List<ApplicationResponse> list(UUID userId, Status statusFilter, String query) {
        List<JobApplicationEntity> entities;
        if (query == null || query.isBlank()) {
            entities = statusFilter == null
                    ? repository.findByUserIdOrderByAppliedDateDesc(userId)
                    : repository.findByUserIdAndStatusOrderByAppliedDateDesc(userId, statusFilter);
        } else {
            String pattern = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
            entities = statusFilter == null
                    ? repository.search(userId, pattern)
                    : repository.searchByStatus(userId, statusFilter, pattern);
        }
        return entities.stream().map(mapper::toResponse).toList();
    }

    public ApplicationResponse get(UUID userId, UUID id) {
        return mapper.toResponse(findOwnedOrThrow(userId, id));
    }

    @Transactional
    public ApplicationResponse update(UUID userId, UUID id, UpdateApplicationRequest request) {
        JobApplicationEntity entity = findOwnedOrThrow(userId, id);
        Status previous = entity.getStatus();
        if (request.company() != null) entity.setCompany(request.company());
        if (request.position() != null) entity.setPosition(request.position());
        if (request.url() != null) entity.setUrl(request.url());
        if (request.notes() != null) entity.setNotes(request.notes());
        if (request.status() != null) entity.setStatus(request.status());
        if (request.appliedDate() != null) entity.setAppliedDate(request.appliedDate());
        entity.setUpdatedAt(Instant.now());

        ApplicationResponse response = mapper.toResponse(repository.save(entity));
        if (request.status() != null && request.status() != previous) {
            meterRegistry.counter("jobtrackr.applications.status.changed", "to", request.status().name()).increment();
        }
        return response;
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        repository.delete(findOwnedOrThrow(userId, id));
    }

    public StatsResponse stats(UUID userId) {
        long postule = repository.countByUserIdAndStatus(userId, Status.POSTULE);
        long entretien = repository.countByUserIdAndStatus(userId, Status.ENTRETIEN);
        long refuse = repository.countByUserIdAndStatus(userId, Status.REFUSE);
        long offre = repository.countByUserIdAndStatus(userId, Status.OFFRE);
        return new StatsResponse(postule, entretien, refuse, offre, postule + entretien + refuse + offre);
    }

    private JobApplicationEntity findOwnedOrThrow(UUID userId, UUID id) {
        return repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable : " + id));
    }
}
