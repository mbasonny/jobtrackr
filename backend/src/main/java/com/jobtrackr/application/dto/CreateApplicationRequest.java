package com.jobtrackr.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateApplicationRequest(
        @NotBlank(message = "L'entreprise est requise")
        @Size(max = 255, message = "255 caractères maximum")
        String company,

        @NotBlank(message = "Le poste est requis")
        @Size(max = 255, message = "255 caractères maximum")
        String position,

        @Size(max = 255, message = "255 caractères maximum")
        @Pattern(regexp = "^$|^https?://.+", message = "L'URL doit commencer par http:// ou https://")
        String url,

        @Size(max = 2000, message = "2000 caractères maximum")
        String notes,

        @NotNull(message = "La date de candidature est requise")
        @PastOrPresent(message = "La date de candidature ne peut pas être dans le futur")
        LocalDate appliedDate
) {
}
