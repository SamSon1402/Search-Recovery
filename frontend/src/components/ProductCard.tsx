import { useEffect, useState } from "react";
import { searchOpenMedia } from "../api/client";
import type { OpenMedia, RankedProduct } from "../types";

interface Props {
  product: RankedProduct;
  onAdd(): Promise<void>;
}

export function ProductCard({ product, onAdd }: Props) {
  const [media, setMedia] = useState<OpenMedia | null>(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    let cancelled = false;

    searchOpenMedia(`${product.name} grocery`).then((result) => {
      if (!cancelled) setMedia(result);
    });

    return () => {
      cancelled = true;
    };
  }, [product.id, product.name]);

  async function add() {
    setBusy(true);
    try {
      await onAdd();
    } finally {
      setBusy(false);
    }
  }

  return (
    <article className="product-card">
      <div className="media">
        {media ? (
          <>
            <img src={media.src} alt={product.name} />
            <a href={media.source} target="_blank" rel="noreferrer">
              {media.license}
              {media.creator ? ` · ${media.creator}` : ""}
            </a>
          </>
        ) : (
          <div className="media-fallback" />
        )}
      </div>

      <div className="copy">
        <span>
          {product.category} · {Math.round(product.score * 100)}% match
        </span>
        <h3>{product.name}</h3>
        <p>{product.reasons[0]}</p>
        <button disabled={busy} onClick={add}>
          {busy ? "Adding" : "Add"}
        </button>
      </div>
    </article>
  );
}
