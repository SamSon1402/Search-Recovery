package app.picnic.searchrecovery.domain;

import java.util.Set;

public record SearchInterpretation(
        String originalQuery,
        String normalizedQuery,
        String correctedQuery,
        String inferredCategory,
        Set<String> attributes,
        RecoveryType recoveryType,
        double confidence
) {}
