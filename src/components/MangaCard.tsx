import type { MangaItem } from "../types";
import { FALLBACK_ICON, safeHttpsUrl } from "../utils/storage";

interface MangaCardProps {
  item: MangaItem;
  isBookmarked: boolean;
  onToggleBookmark: (item: MangaItem) => void;
}

export function MangaCard({ item, isBookmarked, onToggleBookmark }: MangaCardProps) {
  const coverSrc = safeHttpsUrl(item.coverUrl) || FALLBACK_ICON;

  return (
    <article className="glass card">
      <img
        src={coverSrc}
        alt={item.title}
        loading="lazy"
        onError={(e) => {
          const img = e.currentTarget;
          if (!img.src.endsWith(FALLBACK_ICON)) {
            img.src = FALLBACK_ICON;
          }
        }}
      />
      <div className="card-body">
        <div className="card-meta">
          <span className="badge">{(item.originalLanguage || "??").toUpperCase()}</span>
          {item.genres[0] ? (
            <span className="badge badge-subtle">{item.genres[0]}</span>
          ) : null}
        </div>
        <div className="card-title" title={item.title}>
          {item.title}
        </div>
        <div className="card-footer">
          <button
            type="button"
            className={isBookmarked ? "btn btn-secondary btn-compact" : "btn btn-compact"}
            onClick={() => onToggleBookmark(item)}
          >
            {isBookmarked ? "Tersimpan" : "Favoritkan"}
          </button>
        </div>
      </div>
    </article>
  );
}
