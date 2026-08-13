import { FormEvent, useEffect, useState } from "react";
import {
  recordSearchEvent,
  runSearch,
} from "./api/client";
import { ProductCard } from "./components/ProductCard";
import { RecoveryPanel } from "./components/RecoveryPanel";
import type {
  SearchMode,
  SearchRequest,
  SearchResponse,
} from "./types";

const SESSION_ID = `search-${crypto.randomUUID()}`;

const initialRequest: SearchRequest = {
  sessionId: SESSION_ID,
  query: "mozarella light",
  mode: "AUTO",
  basketTags: ["TOMATO", "SALAD"],
};

export default function App() {
  const [query, setQuery] = useState(initialRequest.query);
  const [mode, setMode] = useState<SearchMode>("AUTO");
  const [response, setResponse] =
    useState<SearchResponse | null>(null);
  const [basketAdds, setBasketAdds] = useState(0);
  const [error, setError] = useState<string | null>(null);

  async function search(nextMode = mode, nextQuery = query) {
    try {
      setError(null);

      const request: SearchRequest = {
        ...initialRequest,
        query: nextQuery,
        mode: nextMode,
      };

      const data = await runSearch(request);
      setResponse(data);
      setMode(nextMode);

      await recordSearchEvent(
        SESSION_ID,
        nextQuery,
        "RESULT_VIEW",
      );
    } catch (e) {
      setError(
        e instanceof Error ? e.message : "Search request failed",
      );
    }
  }

  useEffect(() => {
    search("AUTO", initialRequest.query);
  }, []);

  async function submit(event: FormEvent) {
    event.preventDefault();

    await recordSearchEvent(
      SESSION_ID,
      query,
      "QUERY_REFORMULATED",
    );

    await search("AUTO", query);
  }

  async function changeMode(nextMode: SearchMode) {
    await search(nextMode, query);
  }

  async function addProduct(productId: string) {
    await recordSearchEvent(
      SESSION_ID,
      query,
      "ADD_TO_BASKET",
      productId,
    );

    setBasketAdds((value) => value + 1);
  }

  return (
    <main className="shell">
      <section className="hero">
        <span className="eyebrow">Search recovery</span>
        <h1>
          Turn weak grocery searches into a useful result instead of a dead
          end.
        </h1>
        <p>
          The interface makes recovery visible and reversible: customers
          can accept a correction, keep exact wording, or broaden to the
          inferred category.
        </p>
      </section>

      <form className="search-bar" onSubmit={submit}>
        <input
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          aria-label="Search groceries"
        />
        <button type="submit">Search</button>
      </form>

      {error && <div className="error-banner">{error}</div>}

      {response && (
        <section className="workspace">
          <div className="results">
            <header className="results-header">
              <div>
                <span>Recovered search</span>
                <strong>
                  {response.resultCount} results for{" "}
                  {response.interpretedQuery}
                </strong>
              </div>
              <div className="basket-stat">
                <span>Basket adds</span>
                <strong>{basketAdds}</strong>
              </div>
            </header>

            <div className="product-grid">
              {response.results.slice(0, 6).map((product) => (
                <ProductCard
                  key={product.id}
                  product={product}
                  onAdd={() => addProduct(product.id)}
                />
              ))}
            </div>
          </div>

          <RecoveryPanel
            response={response}
            onMode={changeMode}
          />
        </section>
      )}
    </main>
  );
}
