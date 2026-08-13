export type SearchMode = "AUTO" | "EXACT" | "CATEGORY";

export type SearchEventType =
  | "RESULT_VIEW"
  | "ADD_TO_BASKET"
  | "QUERY_REFORMULATED";

export interface SearchRequest {
  sessionId: string;
  query: string;
  mode: SearchMode;
  basketTags: string[];
}

export interface RankedProduct {
  id: string;
  name: string;
  category: string;
  score: number;
  reasons: string[];
  attributes: string[];
}

export interface SearchResponse {
  sessionId: string;
  policyVersion: string;
  originalQuery: string;
  interpretedQuery: string;
  inferredCategory?: string;
  preservedAttributes: string[];
  recoveryType: string;
  appliedMode: SearchMode;
  confidence: number;
  resultCount: number;
  results: RankedProduct[];
}

export interface OpenMedia {
  src: string;
  source: string;
  license: string;
  creator?: string;
}
