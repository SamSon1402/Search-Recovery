import type {
  OpenMedia,
  SearchEventType,
  SearchRequest,
  SearchResponse,
} from "../types";

const API_BASE =
  import.meta.env.VITE_API_BASE ?? "http://localhost:8082";

export async function runSearch(
  request: SearchRequest,
): Promise<SearchResponse> {
  const response = await fetch(`${API_BASE}/api/v1/search`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(request),
  });

  if (!response.ok) {
    throw new Error(`Search request failed: ${response.status}`);
  }

  return response.json();
}

export async function recordSearchEvent(
  sessionId: string,
  query: string,
  eventType: SearchEventType,
  productId?: string,
): Promise<void> {
  const response = await fetch(`${API_BASE}/api/v1/search/events`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      sessionId,
      query,
      productId,
      eventType,
    }),
  });

  if (!response.ok) {
    throw new Error(`Search event failed: ${response.status}`);
  }
}

export async function searchOpenMedia(
  query: string,
): Promise<OpenMedia | null> {
  const params = new URLSearchParams({
    q: query,
    license: "cc0,pdm",
    page_size: "8",
    mature: "false",
    filter_dead: "true",
  });

  const response = await fetch(
    `https://api.openverse.org/v1/images/?${params.toString()}`,
  );

  if (!response.ok) return null;

  const data = await response.json();

  const item = (data.results ?? []).find(
    (entry: any) =>
      entry.thumbnail &&
      (entry.license === "cc0" || entry.license === "pdm"),
  );

  if (!item) return null;

  return {
    src: item.thumbnail,
    source:
      item.foreign_landing_url ??
      item.detail_url ??
      "https://openverse.org/",
    license: String(item.license).toUpperCase(),
    creator: item.creator ?? undefined,
  };
}
