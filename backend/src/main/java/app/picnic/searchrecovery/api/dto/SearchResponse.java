package app.picnic.searchrecovery.api.dto;

import app.picnic.searchrecovery.domain.RankedProduct;
import app.picnic.searchrecovery.domain.RecoveryType;
import app.picnic.searchrecovery.domain.SearchMode;

import java.util.List;
import java.util.Set;

public record SearchResponse(
        String sessionId,
        String policyVersion,
        String originalQuery,
        String interpretedQuery,
        String inferredCategory,
        Set<String> preservedAttributes,
        RecoveryType recoveryType,
        SearchMode appliedMode,
        double confidence,
        int resultCount,
        List<RankedProduct> results
) {}
