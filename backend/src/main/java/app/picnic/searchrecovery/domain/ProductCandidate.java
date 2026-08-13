package app.picnic.searchrecovery.domain;

import java.util.Set;

public record ProductCandidate(
        String id,
        String name,
        String category,
        Set<String> terms,
        Set<String> attributes,
        Set<String> tags,
        double popularity
) {}
