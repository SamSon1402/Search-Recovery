"""
Offline evaluation for Search Recovery.

Expected candidate-level input columns:
- query_id
- mode
- label_relevant
- label_added
- term_match
- category_match
- attribute_match
- basket_complement
- popularity
- recovery_penalty

This evaluates:
- NDCG@5
- hit-rate@5
- add-rate@5
- recovery precision for changed queries
"""

from __future__ import annotations

from pathlib import Path

import numpy as np
import pandas as pd
from sklearn.metrics import ndcg_score


WEIGHTS = {
    "term_match": 0.42,
    "category_match": 0.22,
    "attribute_match": 0.20,
    "basket_complement": 0.08,
    "popularity": 0.08,
}


def score(frame: pd.DataFrame) -> pd.Series:
    positive = sum(
        weight * frame[column]
        for column, weight in WEIGHTS.items()
    )

    return (positive - frame["recovery_penalty"]).clip(0.0, 1.0)


def ndcg_at_5(frame: pd.DataFrame) -> float:
    values: list[float] = []

    for _, group in frame.groupby("query_id"):
        if group["label_relevant"].sum() == 0:
            continue

        y_true = group["label_relevant"].to_numpy(dtype=float)[None, :]
        y_score = group["score"].to_numpy(dtype=float)[None, :]
        values.append(ndcg_score(y_true, y_score, k=5))

    return float(np.mean(values)) if values else 0.0


def hit_rate_at_5(frame: pd.DataFrame, label: str) -> float:
    hits = []

    for _, group in frame.groupby("query_id"):
        top = group.nlargest(5, "score")
        hits.append(int(top[label].max() == 1))

    return float(np.mean(hits)) if hits else 0.0


def recovery_precision(frame: pd.DataFrame) -> float:
    changed = frame[
        frame["mode"].isin(["AUTO", "CATEGORY"])
    ]

    if changed.empty:
        return 0.0

    top = (
        changed.sort_values(
            ["query_id", "score"],
            ascending=[True, False],
        )
        .groupby("query_id")
        .head(1)
    )

    return float(top["label_relevant"].mean())


def evaluate(frame: pd.DataFrame) -> dict[str, float]:
    scored = frame.copy()
    scored["score"] = score(scored)

    return {
        "ndcg@5": ndcg_at_5(scored),
        "relevant_hit_rate@5": hit_rate_at_5(
            scored,
            "label_relevant",
        ),
        "add_rate@5": hit_rate_at_5(
            scored,
            "label_added",
        ),
        "recovery_precision": recovery_precision(scored),
    }


def main() -> None:
    source = Path("search_candidates.parquet")

    if not source.exists():
        raise SystemExit(
            "search_candidates.parquet is required. "
            "Build it from the search event model before evaluation."
        )

    frame = pd.read_parquet(source)
    metrics = evaluate(frame)

    for name, value in metrics.items():
        print(f"{name:24s} {value:.4f}")


if __name__ == "__main__":
    main()
