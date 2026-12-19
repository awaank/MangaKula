import { useCallback, useEffect, useMemo, useState } from "react";
import { BottomNav } from "./components/BottomNav";
import { DiscoverView } from "./components/DiscoverView";
import { FavoritesView } from "./components/FavoritesView";
import { HeroBanner } from "./components/HeroBanner";
import { ProfileView } from "./components/ProfileView";
import { RecommendView } from "./components/RecommendView";
import type { MangaItem, TabId, UserProfile } from "./types";
import { loadBookmarks, loadProfile, saveBookmarks, saveProfile } from "./utils/storage";

export default function App() {
  const [activeTab, setActiveTab] = useState<TabId>("discover");
  const [bookmarks, setBookmarks] = useState<MangaItem[]>(() => loadBookmarks());
  const [profile, setProfile] = useState<UserProfile>(() => loadProfile());
  const [catalogItems, setCatalogItems] = useState<MangaItem[]>([]);
  const [toast, setToast] = useState<string | null>(null);

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(null), 2400);
    return () => window.clearTimeout(timer);
  }, [toast]);

  const bookmarkedIds = useMemo(
    () => new Set(bookmarks.map((item) => item.id)),
    [bookmarks],
  );

  const handleToggleBookmark = useCallback((item: MangaItem) => {
    setBookmarks((prev) => {
      const exists = prev.some((b) => b.id === item.id);
      const next = exists ? prev.filter((b) => b.id !== item.id) : [item, ...prev];
      saveBookmarks(next);
      setToast(exists ? "Dihapus dari favorit." : "Ditambahkan ke favorit.");
      return next;
    });
  }, []);

  const handleSaveProfile = useCallback((next: UserProfile) => {
    setProfile(next);
    const saved = saveProfile(next);
    setToast(saved ? "Profil tersimpan." : "Gagal menyimpan profil (ruang browser penuh).");
  }, []);

  const handleResultsLoaded = useCallback((items: MangaItem[]) => {
    setCatalogItems(items);
  }, []);

  return (
    <main className="app-shell">
      {toast ? (
        <div className="toast" role="status" aria-live="polite">
          {toast}
        </div>
      ) : null}

      <HeroBanner />

      {activeTab === "discover" ? (
        <DiscoverView
          bookmarkedIds={bookmarkedIds}
          onToggleBookmark={handleToggleBookmark}
          onResultsLoaded={handleResultsLoaded}
        />
      ) : null}

      {activeTab === "favorites" ? (
        <FavoritesView
          bookmarks={bookmarks}
          onToggleBookmark={handleToggleBookmark}
        />
      ) : null}

      {activeTab === "recommend" ? <RecommendView /> : null}

      {activeTab === "profile" ? (
        <ProfileView
          profile={profile}
          bookmarks={bookmarks}
          catalogItems={catalogItems}
          onSaveProfile={handleSaveProfile}
        />
      ) : null}

      <BottomNav
        activeTab={activeTab}
        bookmarkCount={bookmarks.length}
        onSelect={setActiveTab}
      />
    </main>
  );
}
