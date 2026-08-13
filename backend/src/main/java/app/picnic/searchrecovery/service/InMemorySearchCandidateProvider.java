package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.ProductCandidate;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class InMemorySearchCandidateProvider implements SearchCandidateProvider {

    private final List<ProductCandidate> products = List.of(
            new ProductCandidate(
                    "prod-light-mozzarella",
                    "Light mozzarella",
                    "CHEESE",
                    Set.of("mozzarella", "light", "cheese"),
                    Set.of("LOW_FAT"),
                    Set.of("ITALIAN", "SALAD", "PIZZA"),
                    0.88
            ),
            new ProductCandidate(
                    "prod-mozzarella",
                    "Mozzarella",
                    "CHEESE",
                    Set.of("mozzarella", "cheese"),
                    Set.of(),
                    Set.of("ITALIAN", "SALAD", "PIZZA"),
                    0.94
            ),
            new ProductCandidate(
                    "prod-mini-mozzarella",
                    "Mini mozzarella",
                    "CHEESE",
                    Set.of("mini", "mozzarella", "cheese"),
                    Set.of(),
                    Set.of("SALAD", "SNACK"),
                    0.82
            ),
            new ProductCandidate(
                    "prod-grated-mozzarella",
                    "Grated mozzarella",
                    "CHEESE",
                    Set.of("grated", "mozzarella", "cheese"),
                    Set.of(),
                    Set.of("PIZZA", "PASTA"),
                    0.86
            ),
            new ProductCandidate(
                    "prod-organic-mozzarella",
                    "Organic mozzarella",
                    "CHEESE",
                    Set.of("organic", "mozzarella", "cheese"),
                    Set.of("ORGANIC"),
                    Set.of("ITALIAN"),
                    0.71
            ),
            new ProductCandidate(
                    "prod-light-cheese",
                    "Light cheese slices",
                    "CHEESE",
                    Set.of("light", "cheese", "slices"),
                    Set.of("LOW_FAT"),
                    Set.of("SANDWICH"),
                    0.80
            ),
            new ProductCandidate(
                    "prod-tomato",
                    "Fresh tomatoes",
                    "VEGETABLE",
                    Set.of("fresh", "tomato", "tomatoes"),
                    Set.of(),
                    Set.of("SALAD", "ITALIAN"),
                    0.97
            )
    );

    @Override
    public List<ProductCandidate> retrieve(
            String query,
            String category,
            Set<String> attributes
    ) {
        Set<String> queryTerms = Set.of(query.toLowerCase(Locale.ROOT).split(" "));

        return products.stream()
                .filter(product ->
                        category == null
                                || product.category().equals(category)
                                || product.terms().stream().anyMatch(queryTerms::contains)
                )
                .filter(product ->
                        attributes.isEmpty()
                                || product.attributes().containsAll(attributes)
                                || product.category().equals(category)
                )
                .toList();
    }
}
