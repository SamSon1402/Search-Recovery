package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.ProductCandidate;
import app.picnic.searchrecovery.domain.RankedProduct;
import app.picnic.searchrecovery.domain.SearchInterpretation;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SearchRankingService {

    public List<RankedProduct> rank(
            List<ProductCandidate> candidates,
            SearchInterpretation interpretation,
            RecoveryDecision decision,
            Set<String> basketTags,
            int limit
    ) {
        return candidates.stream()
                .map(candidate ->
                        score(candidate, interpretation, decision, basketTags)
                )
                .sorted(Comparator.comparingDouble(RankedProduct::score).reversed())
                .limit(limit)
                .toList();
    }

    private RankedProduct score(
            ProductCandidate candidate,
            SearchInterpretation interpretation,
            RecoveryDecision decision,
            Set<String> basketTags
    ) {
        Set<String> queryTerms = new HashSet<>(
                List.of(decision.retrievalQuery().split(" "))
        );

        double termMatch = overlap(candidate.terms(), queryTerms);
        double categoryMatch =
                interpretation.inferredCategory() != null
                        && candidate.category().equals(interpretation.inferredCategory())
                        ? 1.0
                        : 0.0;

        double attributeMatch =
                interpretation.attributes().isEmpty()
                        ? 0.5
                        : overlap(candidate.attributes(), interpretation.attributes());

        double basketComplement =
                basketTags.isEmpty()
                        ? 0.5
                        : overlap(candidate.tags(), basketTags);

        double raw =
                0.42 * termMatch
                + 0.22 * categoryMatch
                + 0.20 * attributeMatch
                + 0.08 * basketComplement
                + 0.08 * candidate.popularity()
                - decision.recoveryPenalty();

        double score = clamp(raw, 0.0, 1.0);

        return new RankedProduct(
                candidate.id(),
                candidate.name(),
                candidate.category(),
                round(score),
                reasons(candidate, interpretation, decision, basketTags),
                candidate.attributes().stream().sorted().toList()
        );
    }

    private List<String> reasons(
            ProductCandidate product,
            SearchInterpretation interpretation,
            RecoveryDecision decision,
            Set<String> basketTags
    ) {
        List<String> reasons = new ArrayList<>();

        if (product.terms().stream().anyMatch(
                term -> decision.retrievalQuery().contains(term)
        )) {
            reasons.add("Strong match to the interpreted search terms");
        }

        if (interpretation.inferredCategory() != null
                && product.category().equals(interpretation.inferredCategory())) {
            reasons.add("Matches the inferred grocery category");
        }

        if (!interpretation.attributes().isEmpty()
                && product.attributes().containsAll(interpretation.attributes())) {
            reasons.add("Preserves the requested product attributes");
        }

        if (overlap(product.tags(), basketTags) > 0.0) {
            reasons.add("Relevant to products already in the basket");
        }

        if (reasons.isEmpty()) {
            reasons.add("High baseline catalogue relevance");
        }

        return reasons.stream().limit(3).toList();
    }

    private double overlap(Set<String> left, Set<String> right) {
        if (left == null || right == null || left.isEmpty() || right.isEmpty()) {
            return 0.0;
        }

        Set<String> normalizedRight = new HashSet<>();
        for (String value : right) {
            normalizedRight.add(value.toUpperCase(Locale.ROOT));
        }

        long matches = left.stream()
                .map(value -> value.toUpperCase(Locale.ROOT))
                .filter(normalizedRight::contains)
                .count();

        return (double) matches / Math.max(1, Math.min(left.size(), right.size()));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
