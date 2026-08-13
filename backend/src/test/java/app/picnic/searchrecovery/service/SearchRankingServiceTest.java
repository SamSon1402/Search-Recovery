package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.SearchMode;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SearchRankingServiceTest {

    private final QueryUnderstandingService understanding =
            new QueryUnderstandingService();

    private final RecoveryPolicy policy =
            new RecoveryPolicy(0.72);

    private final SearchCandidateProvider candidates =
            new InMemorySearchCandidateProvider();

    private final SearchRankingService ranking =
            new SearchRankingService();

    @Test
    void lowFatMozzarellaRanksAttributeMatchFirst() {
        var interpretation =
                understanding.understand("mozarella light");

        var decision =
                policy.decide(SearchMode.AUTO, interpretation);

        var retrieved =
                candidates.retrieve(
                        decision.retrievalQuery(),
                        decision.category(),
                        interpretation.attributes()
                );

        var ranked =
                ranking.rank(
                        retrieved,
                        interpretation,
                        decision,
                        Set.of("TOMATO", "SALAD"),
                        5
                );

        assertThat(ranked).isNotEmpty();
        assertThat(ranked.getFirst().name())
                .isEqualTo("Light mozzarella");
    }
}
