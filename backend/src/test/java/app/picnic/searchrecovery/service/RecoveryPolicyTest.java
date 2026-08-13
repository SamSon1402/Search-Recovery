package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.SearchMode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecoveryPolicyTest {

    private final QueryUnderstandingService understanding =
            new QueryUnderstandingService();

    private final RecoveryPolicy policy =
            new RecoveryPolicy(0.72);

    @Test
    void autoModeRecoversHighConfidenceQuery() {
        var interpretation =
                understanding.understand("mozarella light");

        var decision =
                policy.decide(SearchMode.AUTO, interpretation);

        assertThat(decision.appliedMode())
                .isEqualTo(SearchMode.AUTO);

        assertThat(decision.retrievalQuery())
                .contains("mozzarella");
    }

    @Test
    void exactModeNeverSilentlyRewritesQuery() {
        var interpretation =
                understanding.understand("mozarella light");

        var decision =
                policy.decide(SearchMode.EXACT, interpretation);

        assertThat(decision.appliedMode())
                .isEqualTo(SearchMode.EXACT);

        assertThat(decision.retrievalQuery())
                .isEqualTo("mozarella light");
    }
}
