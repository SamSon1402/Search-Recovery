package app.picnic.searchrecovery.api.dto;

import app.picnic.searchrecovery.domain.SearchEventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SearchEventRequest(
        @NotBlank String sessionId,
        @NotBlank String query,
        String productId,
        @NotNull SearchEventType eventType
) {}
