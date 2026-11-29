package com.jobtrackr.application.dto;

import com.jobtrackr.application.Status;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Mise à jour partielle : seuls les champs non nuls sont appliqués. */
public record UpdateApplicationRequest(
        @Size(min = 1, max = 255, message = "Entre 1 et 255 caractères")
        String company,

        @Size(min = 1, max = 255, message = "Entre 1 et 255 caractères")
        String position,

        @Size(max = 255, message = "255 caractères maximum")
        @Pattern(regexp = "^$|^https?://.+", message = "L'URL doit commencer par http:// ou https://")
        String url,

        @Size(max = 2000, message = "2000 caractères maximum")
        String notes,

        Status status,

        @PastOrPresent(message = "La date de candidature ne peut pas être dans le futur")
        LocalDate appliedDate
) {
}
