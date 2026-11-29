package com.jobtrackr.auth.dto;

import java.util.UUID;

public record MeResponse(UUID id, String email, String fullName, String role) {
}
