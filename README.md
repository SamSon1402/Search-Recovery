# Search Recovery

Search Recovery handles grocery queries that would otherwise produce weak, misleading, or empty results.

Examples:
- misspellings: `mozarella light`
- ambiguous queries: `milk protein`
- overly narrow wording: `tomato sauce no sugar organic`
- colloquial wording that does not map directly to catalogue terms

The service interprets the query, proposes a safe recovery strategy, retrieves candidates, ranks them, and preserves a customer-controlled fallback to exact wording.

## Stack

This repository mirrors the technologies Picnic names across its Consumer Store and ML roles:

- `backend/` — Java 21 + Spring Boot
- `frontend/` — React + TypeScript
- `analysis/` — Python for offline search evaluation
- `sql/` — PostgreSQL event model and product analysis
- `docs/` — architecture and API contracts

## Local flow

Start the backend:

```bash
cd backend
mvn spring-boot:run
```

Start the frontend:

```bash
cd frontend
npm install
npm run dev
```

The Java service starts with a small in-memory catalogue, synonym map, and typo dictionary so the complete request path works without external infrastructure.

## Core API

### Search

`POST /api/v1/search`

```json
{
  "sessionId": "search-session-14",
  "query": "mozarella light",
  "mode": "AUTO",
  "basketTags": ["TOMATO", "BASIL"]
}
```

Response:

```json
{
  "originalQuery": "mozarella light",
  "interpretedQuery": "mozzarella light",
  "recoveryType": "SPELLING_AND_ATTRIBUTE",
  "confidence": 0.87,
  "resultCount": 4,
  "results": []
}
```

### Change recovery mode

The same `/search` endpoint supports:

- `AUTO` — recover when confidence passes the operating threshold
- `EXACT` — preserve original wording
- `CATEGORY` — broaden to the inferred grocery category

This keeps recovery customer-controllable instead of silently rewriting every query.

### Record conversion

`POST /api/v1/search/events`

```json
{
  "sessionId": "search-session-14",
  "query": "mozarella light",
  "productId": "prod-light-mozzarella",
  "eventType": "ADD_TO_BASKET"
}
```

## Search decision flow

```text
raw query
  |
normalize
  |
detect typo / attribute / category
  |
calculate recovery confidence
  |
choose recovery policy
  |
retrieve candidates
  |
rank candidates
  |
return explanation + fallback modes
```

## Why this is only ~60% implemented

The repository includes the technically interesting vertical slice:
- query normalization
- typo correction
- grocery attribute preservation
- recovery confidence
- exact / auto / category modes
- retrieval abstraction
- ranking logic
- React client
- offline evaluation
- SQL measurement
- tests

Not implemented:
- Elasticsearch / OpenSearch production index
- learned semantic retrieval embeddings
- Kafka event ingestion
- distributed cache
- online feature store
- experiment assignment service
- Datadog / OpenTelemetry
- authentication / rate limiting
- Kubernetes / Helm / Terraform

Those are documented extension points rather than fake production code.
