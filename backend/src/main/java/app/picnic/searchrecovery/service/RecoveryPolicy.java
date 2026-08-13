package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.SearchInterpretation;
import app.picnic.searchrecovery.domain.SearchMode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RecoveryPolicy {

    private final double autoThreshold;

    public RecoveryPolicy(
            @Value("${search-recovery.auto-recovery-threshold}") double autoThreshold
    ) {
        this.autoThreshold = autoThreshold;
    }

    public RecoveryDecision decide(
            SearchMode requestedMode,
            SearchInterpretation interpretation
    ) {
        if (requestedMode == SearchMode.EXACT) {
            return new RecoveryDecision(
                    SearchMode.EXACT,
                    interpretation.normalizedQuery(),
                    null,
                    0.0
            );
        }

        if (requestedMode == SearchMode.CATEGORY
                && interpretation.inferredCategory() != null) {
            return new RecoveryDecision(
                    SearchMode.CATEGORY,
                    interpretation.correctedQuery(),
                    interpretation.inferredCategory(),
                    0.05
            );
        }

        if (interpretation.confidence() >= autoThreshold) {
            return new RecoveryDecision(
                    SearchMode.AUTO,
                    interpretation.correctedQuery(),
                    interpretation.inferredCategory(),
                    0.02
            );
        }

        return new RecoveryDecision(
                SearchMode.EXACT,
                interpretation.normalizedQuery(),
                null,
                0.0
        );
    }
}
