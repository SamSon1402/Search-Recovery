package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.RecoveryType;
import app.picnic.searchrecovery.domain.SearchInterpretation;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QueryUnderstandingService {

    private static final Map<String, String> SPELLING = Map.of(
            "mozarella", "mozzarella",
            "avacado", "avocado",
            "yoghert", "yoghurt",
            "brocoli", "broccoli"
    );

    private static final Map<String, String> TERM_TO_CATEGORY = Map.ofEntries(
            Map.entry("mozzarella", "CHEESE"),
            Map.entry("cheese", "CHEESE"),
            Map.entry("milk", "DAIRY"),
            Map.entry("yoghurt", "DAIRY"),
            Map.entry("pasta", "PASTA"),
            Map.entry("spaghetti", "PASTA"),
            Map.entry("tomato", "VEGETABLE"),
            Map.entry("avocado", "VEGETABLE"),
            Map.entry("bread", "BAKERY")
    );

    private static final Set<String> LOW_FAT_TERMS =
            Set.of("light", "lowfat", "low-fat");

    private static final Set<String> ORGANIC_TERMS =
            Set.of("organic", "bio");

    private static final Set<String> SUGAR_FREE_TERMS =
            Set.of("sugarfree", "sugar-free", "nosugar");

    public SearchInterpretation understand(String query) {
        String normalized = normalize(query);
        List<String> tokens = new ArrayList<>(List.of(normalized.split(" ")));

        boolean spellingChanged = false;

        for (int i = 0; i < tokens.size(); i++) {
            String corrected = SPELLING.get(tokens.get(i));
            if (corrected != null) {
                tokens.set(i, corrected);
                spellingChanged = true;
            }
        }

        String correctedQuery = String.join(" ", tokens);
        Set<String> attributes = extractAttributes(tokens);
        String category = inferCategory(tokens);

        double confidence = confidence(
                normalized,
                correctedQuery,
                category,
                attributes
        );

        RecoveryType recoveryType;
        if (spellingChanged && !attributes.isEmpty()) {
            recoveryType = RecoveryType.SPELLING_AND_ATTRIBUTE;
        } else if (spellingChanged) {
            recoveryType = RecoveryType.SPELLING;
        } else if (category != null) {
            recoveryType = RecoveryType.CATEGORY_EXPANSION;
        } else {
            recoveryType = RecoveryType.NONE;
        }

        return new SearchInterpretation(
                query,
                normalized,
                correctedQuery,
                category,
                attributes,
                recoveryType,
                round(confidence)
        );
    }

    private String normalize(String query) {
        return query.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\- ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private Set<String> extractAttributes(List<String> tokens) {
        Set<String> attributes = new LinkedHashSet<>();
        Set<String> tokenSet = new HashSet<>(tokens);

        if (tokens.stream().anyMatch(LOW_FAT_TERMS::contains)) {
            attributes.add("LOW_FAT");
        }

        if (tokens.stream().anyMatch(ORGANIC_TERMS::contains)) {
            attributes.add("ORGANIC");
        }

        if (tokens.stream().anyMatch(SUGAR_FREE_TERMS::contains)
                || (tokenSet.contains("no") && tokenSet.contains("sugar"))) {
            attributes.add("SUGAR_FREE");
        }

        if (tokenSet.contains("vegetarian")) {
            attributes.add("VEGETARIAN");
        }

        return attributes;
    }

    private String inferCategory(List<String> tokens) {
        for (String token : tokens) {
            String category = TERM_TO_CATEGORY.get(token);
            if (category != null) {
                return category;
            }
        }
        return null;
    }

    private double confidence(
            String normalized,
            String corrected,
            String category,
            Set<String> attributes
    ) {
        double score = 0.35;

        if (!normalized.equals(corrected)) {
            score += 0.30;
        }

        if (category != null) {
            score += 0.20;
        }

        if (!attributes.isEmpty()) {
            score += 0.10;
        }

        if (normalized.length() < 3) {
            score -= 0.20;
        }

        return Math.max(0.0, Math.min(0.95, score));
    }

    private static double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
