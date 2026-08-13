-- 1. Search-to-cart by recovery mode.
WITH searches AS (
    SELECT DISTINCT
        session_id,
        original_query,
        applied_mode
    FROM search_recovery_events
    WHERE event_type = 'SEARCH_EXECUTED'
),
adds AS (
    SELECT DISTINCT
        session_id,
        original_query
    FROM search_recovery_events
    WHERE event_type = 'ADD_TO_BASKET'
)
SELECT
    s.applied_mode,
    COUNT(*) AS searches,
    COUNT(a.session_id) AS searches_with_add,
    ROUND(
        COUNT(a.session_id)::NUMERIC / NULLIF(COUNT(*), 0),
        4
    ) AS search_to_cart
FROM searches s
LEFT JOIN adds a
    USING (session_id, original_query)
GROUP BY s.applied_mode
ORDER BY s.applied_mode;


-- 2. Query reformulation rate.
WITH search_sessions AS (
    SELECT
        session_id,
        COUNT(*) FILTER (
            WHERE event_type = 'QUERY_REFORMULATED'
        ) AS reformulations,
        COUNT(*) FILTER (
            WHERE event_type = 'SEARCH_EXECUTED'
        ) AS searches
    FROM search_recovery_events
    GROUP BY session_id
)
SELECT
    ROUND(
        COUNT(*) FILTER (
            WHERE reformulations > 0
        )::NUMERIC
        / NULLIF(COUNT(*), 0),
        4
    ) AS session_reformulation_rate
FROM search_sessions;


-- 3. Recovery confidence calibration.
WITH outcomes AS (
    SELECT
        session_id,
        original_query,
        MAX(recovery_confidence) AS confidence,
        BOOL_OR(event_type = 'ADD_TO_BASKET') AS converted
    FROM search_recovery_events
    GROUP BY session_id, original_query
)
SELECT
    WIDTH_BUCKET(confidence, 0, 1, 10) AS confidence_bucket,
    COUNT(*) AS queries,
    ROUND(
        AVG(converted::INT)::NUMERIC,
        4
    ) AS conversion_rate
FROM outcomes
GROUP BY confidence_bucket
ORDER BY confidence_bucket;


-- 4. Exact fallback usage after automatic recovery.
WITH recovered AS (
    SELECT DISTINCT
        session_id,
        original_query
    FROM search_recovery_events
    WHERE applied_mode = 'AUTO'
      AND event_type = 'SEARCH_EXECUTED'
),
fallbacks AS (
    SELECT DISTINCT
        session_id,
        original_query
    FROM search_recovery_events
    WHERE applied_mode = 'EXACT'
      AND event_type = 'SEARCH_EXECUTED'
)
SELECT
    COUNT(*) AS recovered_searches,
    COUNT(f.session_id) AS exact_fallbacks,
    ROUND(
        COUNT(f.session_id)::NUMERIC / NULLIF(COUNT(*), 0),
        4
    ) AS exact_fallback_rate
FROM recovered r
LEFT JOIN fallbacks f
    USING (session_id, original_query);
