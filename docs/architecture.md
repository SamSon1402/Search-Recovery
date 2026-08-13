# Architecture

```mermaid
flowchart LR
    UI[React / TypeScript]
    API[Spring Boot Search API]
    UNDERSTAND[Query Understanding]
    POLICY[Recovery Policy]
    RETRIEVE[Candidate Retrieval]
    RANK[Search Ranking]
    CATALOG[Catalogue]
    EVENTS[Search Events]
    SEMANTIC[Future Semantic Retrieval]
    EXP[Experiment Logger]

    UI --> API
    API --> UNDERSTAND
    UNDERSTAND --> POLICY
    POLICY --> RETRIEVE
    RETRIEVE --> CATALOG
    RETRIEVE -. future .-> SEMANTIC
    RETRIEVE --> RANK
    UI --> EVENTS
    EVENTS -. future .-> EXP
```

## Query understanding

`QueryUnderstandingService` produces:
- normalized query
- spelling correction candidates
- inferred category
- inferred attributes
- confidence

The implementation deliberately keeps attributes separate from free-text query terms. This matters because a correction should not accidentally drop intent such as:
- low fat
- vegetarian
- organic
- sugar free

## Recovery policy

`RecoveryPolicy` decides whether to:
- preserve exact wording
- correct spelling
- expand to category
- preserve attributes while widening retrieval

The policy is explicit and testable rather than hidden inside retrieval.

## Candidate retrieval

`SearchCandidateProvider` abstracts catalogue lookup.

The current implementation is in memory.

A production implementation could use:
- lexical retrieval
- semantic embeddings
- query-to-category recall
- inventory and market filters

The provider should only return products orderable in the current customer market.

## Ranking

`SearchRankingService` scores candidates using:
- text/term match
- inferred category match
- attribute preservation
- basket complementarity
- popularity
- recovery penalty

A future learned ranker can replace this scorer without changing HTTP contracts.

## Product guardrails

Recovery should:
- expose what changed
- provide exact-word fallback
- preserve explicit attributes
- avoid category broadening when confidence is low
- measure search-to-cart, zero-result rate, and reformulation rate
- never claim high confidence when query interpretation is ambiguous
