import type { SearchMode, SearchResponse } from "../types";

interface Props {
  response: SearchResponse;
  onMode(mode: SearchMode): void;
}

export function RecoveryPanel({ response, onMode }: Props) {
  return (
    <aside className="recovery-panel">
      <header>
        <strong>Search interpretation</strong>
        <small>{response.policyVersion}</small>
      </header>

      <dl>
        <div>
          <dt>Original</dt>
          <dd>{response.originalQuery}</dd>
        </div>
        <div>
          <dt>Interpreted</dt>
          <dd>{response.interpretedQuery}</dd>
        </div>
        <div>
          <dt>Category</dt>
          <dd>{response.inferredCategory ?? "Unknown"}</dd>
        </div>
        <div>
          <dt>Attributes kept</dt>
          <dd>
            {response.preservedAttributes.length
              ? response.preservedAttributes.join(", ")
              : "None"}
          </dd>
        </div>
        <div>
          <dt>Recovery confidence</dt>
          <dd>{Math.round(response.confidence * 100)}%</dd>
        </div>
      </dl>

      <div className="mode-actions">
        <button
          className={response.appliedMode === "AUTO" ? "active" : ""}
          onClick={() => onMode("AUTO")}
        >
          Corrected
        </button>
        <button
          className={response.appliedMode === "EXACT" ? "active" : ""}
          onClick={() => onMode("EXACT")}
        >
          Exact words
        </button>
        <button
          className={response.appliedMode === "CATEGORY" ? "active" : ""}
          onClick={() => onMode("CATEGORY")}
        >
          Browse category
        </button>
      </div>
    </aside>
  );
}
