package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.SearchMode;

public record RecoveryDecision(
        SearchMode appliedMode,
        String retrievalQuery,
        String category,
        double recoveryPenalty
) {}
