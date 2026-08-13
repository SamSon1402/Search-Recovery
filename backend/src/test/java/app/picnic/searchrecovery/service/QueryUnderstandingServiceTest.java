package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.RecoveryType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QueryUnderstandingServiceTest {

    private final QueryUnderstandingService service =
            new QueryUnderstandingService();

    @Test
    void correctsMozzarellaAndPreservesLowFatIntent() {
        var result = service.understand("mozarella light");

        assertThat(result.correctedQuery())
                .isEqualTo("mozzarella light");

        assertThat(result.attributes())
                .contains("LOW_FAT");

        assertThat(result.inferredCategory())
                .isEqualTo("CHEESE");

        assertThat(result.recoveryType())
                .isEqualTo(RecoveryType.SPELLING_AND_ATTRIBUTE);

        assertThat(result.confidence())
                .isGreaterThan(0.7);
    }

    @Test
    void leavesUnknownQueryLowConfidence() {
        var result = service.understand("xyz thing");

        assertThat(result.inferredCategory()).isNull();
        assertThat(result.confidence()).isLessThan(0.7);
    }
}
