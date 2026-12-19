import type { TabId } from "../types";

interface BottomNavProps {
  activeTab: TabId;
  bookmarkCount: number;
  onSelect: (tab: TabId) => void;
}

const NAV_ITEMS: Array<{ id: TabId; label: string }> = [
  { id: "discover", label: "Jelajahi" },
  { id: "favorites", label: "Favorit" },
  { id: "recommend", label: "Rekomendasi" },
  { id: "profile", label: "Profil" },
];

export function BottomNav({ activeTab, bookmarkCount, onSelect }: BottomNavProps) {
  return (
    <div className="bottom-nav-wrap">
      <nav className="bottom-nav" aria-label="Navigasi utama MangaKula">
        {NAV_ITEMS.map((item) => (
          <button
            key={item.id}
            type="button"
            className={activeTab === item.id ? "nav-item active" : "nav-item"}
            onClick={() => onSelect(item.id)}
            aria-current={activeTab === item.id ? "page" : undefined}
          >
            <span>{item.label}</span>
            {item.id === "favorites" && bookmarkCount > 0 ? (
              <span className="nav-count">{bookmarkCount}</span>
            ) : null}
          </button>
        ))}
      </nav>
    </div>
  );
}
