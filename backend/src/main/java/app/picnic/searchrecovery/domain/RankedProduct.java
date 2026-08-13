package app.picnic.searchrecovery.domain;

import java.util.List;

public record RankedProduct(
        String id,
        String name,
        String category,
        double score,
        List<String> reasons,
        List<String> attributes
) {}
