import { useCallback, useEffect, useState, type FormEvent } from "react";
import { fetchMangaList } from "../api";
import { GENRE_OPTIONS, type MangaItem } from "../types";
import { MangaCard } from "./MangaCard";

interface DiscoverViewProps {
  bookmarkedIds: Set<string>;
  onToggleBookmark: (item: MangaItem) => void;
  onResultsLoaded: (items: MangaItem[]) => void;
}

export function DiscoverView({
  bookmarkedIds,
  onToggleBookmark,
  onResultsLoaded,
}: DiscoverViewProps) {
  const [query, setQuery] = useState("");
  const [originalLanguage, setOriginalLanguage] = useState("");
  const [chapterLanguage, setChapterLanguage] = useState("id");
  const [genreId, setGenreId] = useState("");
  const [items, setItems] = useState<MangaItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const loadCatalog = useCallback(
    async (
      nextQuery: string,
      nextOrig: string,
      nextChap: string,
      nextGenre: string,
    ) => {
      setLoading(true);
      setError(null);
      try {
        const result = await fetchMangaList({
          query: nextQuery,
          originalLanguage: nextOrig,
          chapterLanguage: nextChap,
          genreId: nextGenre,
        });
        setItems(result);
        onResultsLoaded(result);
      } catch {
        setError("Gagal memuat katalog MangaDex. Pastikan server API sedang berjalan.");
      } finally {
        setLoading(false);
      }
    },
    [onResultsLoaded],
  );

  useEffect(() => {
    void loadCatalog("", "", "id", "");
  }, [loadCatalog]);

  function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    void loadCatalog(query, originalLanguage, chapterLanguage, genreId);
  }

  function handleSelectGenre(nextGenre: string) {
    setGenreId(nextGenre);
    void loadCatalog(query, originalLanguage, chapterLanguage, nextGenre);
  }

  return (
    <section aria-label="Jelajahi komik manga">
      <form className="controls" onSubmit={handleSubmit}>
        <input
          className="input"
          type="text"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="Cari judul manga, manhwa, manhua..."
          aria-label="Cari judul komik"
        />
        <select
          className="select"
          value={originalLanguage}
          onChange={(e) => {
            const val = e.target.value;
            setOriginalLanguage(val);
            void loadCatalog(query, val, chapterLanguage, genreId);
          }}
          aria-label="Bahasa asli komik"
        >
          <option value="">Semua Negara</option>
          <option value="id">Indonesia</option>
          <option value="ja">Jepang (Manga)</option>
          <option value="ko">Korea (Manhwa)</option>
          <option value="zh">Tiongkok (Manhua)</option>
          <option value="en">Inggris</option>
        </select>
        <select
          className="select"
          value={chapterLanguage}
          onChange={(e) => {
            const val = e.target.value;
            setChapterLanguage(val);
            void loadCatalog(query, originalLanguage, val, genreId);
          }}
          aria-label="Bahasa terjemahan chapter"
        >
          <option value="id">Bahasa Indonesia</option>
          <option value="en">English</option>
          <option value="">Semua Bahasa</option>
        </select>
        <button className="btn" type="submit" disabled={loading}>
          {loading ? "Memuat..." : "Cari"}
        </button>
      </form>

      <div className="chip-row" role="group" aria-label="Filter genre">
        {GENRE_OPTIONS.map((genre) => (
          <button
            key={genre.label}
            type="button"
            className={genreId === genre.id ? "chip active" : "chip"}
            onClick={() => handleSelectGenre(genre.id)}
          >
            {genre.label}
          </button>
        ))}
      </div>

      {error ? (
        <div className="error-box" role="alert">
          {error}
        </div>
      ) : (
        <p className="status-text">
          {loading
            ? "Memuat katalog dari MangaDex..."
            : `Menampilkan ${items.length} judul komik.`}
        </p>
      )}

      <div className="grid">
        {items.map((item) => (
          <MangaCard
            key={item.id}
            item={item}
            isBookmarked={bookmarkedIds.has(item.id)}
            onToggleBookmark={onToggleBookmark}
          />
        ))}
      </div>
    </section>
  );
}
