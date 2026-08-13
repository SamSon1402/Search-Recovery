package app.picnic.searchrecovery.api.dto;

import app.picnic.searchrecovery.domain.SearchMode;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record SearchRequest(
        @NotBlank String sessionId,
        @NotBlank String query,
        SearchMode mode,
        Set<String> basketTags
) {
    public SearchRequest {
        mode = mode == null ? SearchMode.AUTO : mode;
        basketTags = basketTags == null ? Set.of() : basketTags;
    }
}
