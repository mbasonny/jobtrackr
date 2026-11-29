package com.jobtrackr.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Le nom complet est requis")
        @Size(max = 255, message = "255 caractères maximum")
        String fullName,

        @NotBlank(message = "Le courriel est requis")
        @Email(message = "Adresse courriel invalide")
        String email,

        @NotBlank(message = "Le mot de passe est requis")
        @Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
        String password
) {
}
