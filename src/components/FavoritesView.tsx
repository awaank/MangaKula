import type { MangaItem } from "../types";
import { MangaCard } from "./MangaCard";

interface FavoritesViewProps {
  bookmarks: MangaItem[];
  onToggleBookmark: (item: MangaItem) => void;
}

export function FavoritesView({ bookmarks, onToggleBookmark }: FavoritesViewProps) {
  if (bookmarks.length === 0) {
    return (
      <section className="glass empty-card" aria-label="Bookmark favorit kosong">
        <img
          src="/assets/aistudio/image_db1eaac7.png"
          alt="Belum ada bookmark favorit"
        />
        <h2 style={{ margin: "0 0 8px" }}>Belum Ada Bookmark Favorit</h2>
        <p className="status-text" style={{ margin: 0 }}>
          Simpan manga favoritmu dari tab Jelajahi agar muncul di sini.
        </p>
      </section>
    );
  }

  return (
    <section aria-label="Daftar bookmark favorit">
      <p className="status-text">{bookmarks.length} komik tersimpan di bookmark.</p>
      <div className="grid">
        {bookmarks.map((item) => (
          <MangaCard
            key={item.id}
            item={item}
            isBookmarked
            onToggleBookmark={onToggleBookmark}
          />
        ))}
      </div>
    </section>
  );
}
