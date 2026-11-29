package com.jobtrackr.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Le courriel est requis")
        @Email(message = "Adresse courriel invalide")
        String email,

        @NotBlank(message = "Le mot de passe est requis")
        String password
) {
}
