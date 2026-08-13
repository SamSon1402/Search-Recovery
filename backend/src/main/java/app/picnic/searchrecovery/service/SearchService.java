package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.api.dto.SearchRequest;
import app.picnic.searchrecovery.api.dto.SearchResponse;
import app.picnic.searchrecovery.domain.SearchInterpretation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final QueryUnderstandingService understanding;
    private final RecoveryPolicy recoveryPolicy;
    private final SearchCandidateProvider candidateProvider;
    private final SearchRankingService rankingService;
    private final String policyVersion;

    public SearchService(
            QueryUnderstandingService understanding,
            RecoveryPolicy recoveryPolicy,
            SearchCandidateProvider candidateProvider,
            SearchRankingService rankingService,
            @Value("${search-recovery.policy-version}") String policyVersion
    ) {
        this.understanding = understanding;
        this.recoveryPolicy = recoveryPolicy;
        this.candidateProvider = candidateProvider;
        this.rankingService = rankingService;
        this.policyVersion = policyVersion;
    }

    public SearchResponse search(SearchRequest request) {
        SearchInterpretation interpretation =
                understanding.understand(request.query());

        RecoveryDecision decision =
                recoveryPolicy.decide(request.mode(), interpretation);

        var candidates = candidateProvider.retrieve(
                decision.retrievalQuery(),
                decision.category(),
                interpretation.attributes()
        );

        var ranked = rankingService.rank(
                candidates,
                interpretation,
                decision,
                request.basketTags(),
                12
        );

        String interpretedQuery = switch (decision.appliedMode()) {
            case EXACT -> interpretation.normalizedQuery();
            case CATEGORY -> interpretation.inferredCategory() == null
                    ? interpretation.correctedQuery()
                    : interpretation.inferredCategory().toLowerCase();
            case AUTO -> interpretation.correctedQuery();
        };

        return new SearchResponse(
                request.sessionId(),
                policyVersion,
                interpretation.originalQuery(),
                interpretedQuery,
                interpretation.inferredCategory(),
                interpretation.attributes(),
                interpretation.recoveryType(),
                decision.appliedMode(),
                interpretation.confidence(),
                ranked.size(),
                ranked
        );
    }
}
