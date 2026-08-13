package app.picnic.searchrecovery.service;

import app.picnic.searchrecovery.domain.ProductCandidate;

import java.util.List;
import java.util.Set;

public interface SearchCandidateProvider {
    List<ProductCandidate> retrieve(
            String query,
            String category,
            Set<String> attributes
    );
}
