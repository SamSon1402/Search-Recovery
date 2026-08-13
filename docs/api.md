# API

## POST /api/v1/search

### Request

```json
{
  "sessionId": "s-1",
  "query": "mozarella light",
  "mode": "AUTO",
  "basketTags": ["TOMATO"]
}
```

### Modes

`AUTO`
- applies recovery only if the policy is confident enough

`EXACT`
- searches the original normalized terms

`CATEGORY`
- searches the inferred category while retaining explicit product attributes where possible

## POST /api/v1/search/events

Event types:
- `RESULT_VIEW`
- `ADD_TO_BASKET`
- `QUERY_REFORMULATED`

The current implementation accepts events and returns acknowledgement.

A production implementation should emit them to the experimentation and analytics pipeline.
