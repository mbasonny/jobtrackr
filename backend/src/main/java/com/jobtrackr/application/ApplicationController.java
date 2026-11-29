package com.jobtrackr.application;

import com.jobtrackr.application.dto.ApplicationResponse;
import com.jobtrackr.application.dto.CreateApplicationRequest;
import com.jobtrackr.application.dto.StatsResponse;
import com.jobtrackr.application.dto.UpdateApplicationRequest;
import com.jobtrackr.auth.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Candidatures", description = "CRUD des candidatures de l'utilisateur connecté")
@SecurityRequirement(name = "bearerAuth")
public class ApplicationController {

    private final ApplicationService service;

    @PostMapping
    @Operation(summary = "Créer une candidature (statut POSTULE par défaut)")
    public ResponseEntity<ApplicationResponse> create(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody CreateApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(principal.getId(), request));
    }

    @GetMapping
    @Operation(summary = "Lister les candidatures, filtrables par statut et par mot-clé (entreprise ou poste)")
    public List<ApplicationResponse> list(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) String q) {
        return service.list(principal.getId(), status, q);
    }

    @GetMapping("/stats")
    @Operation(summary = "Nombre de candidatures par statut (tableau de bord)")
    public StatsResponse stats(@AuthenticationPrincipal CustomUserDetails principal) {
        return service.stats(principal.getId());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une candidature")
    public ApplicationResponse get(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id) {
        return service.get(principal.getId(), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une candidature (seuls les champs fournis sont modifiés)")
    public ApplicationResponse update(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateApplicationRequest request) {
        return service.update(principal.getId(), id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une candidature")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable UUID id) {
        service.delete(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
