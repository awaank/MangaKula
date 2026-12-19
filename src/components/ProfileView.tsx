import { useMemo, useState, type ChangeEvent, type FormEvent } from "react";
import type { MangaItem, UserProfile } from "../types";
import {
  FALLBACK_ICON,
  countWords,
  safeAvatarUrl,
  safeHttpsUrl,
  trimToMaxWords,
} from "../utils/storage";

interface ProfileViewProps {
  profile: UserProfile;
  bookmarks: MangaItem[];
  catalogItems: MangaItem[];
  onSaveProfile: (next: UserProfile) => void;
}

export function ProfileView({
  profile,
  bookmarks,
  catalogItems,
  onSaveProfile,
}: ProfileViewProps) {
  const [displayName, setDisplayName] = useState(profile.displayName);
  const [bio, setBio] = useState(profile.bio);
  const [avatarDataUrl, setAvatarDataUrl] = useState(profile.avatarDataUrl);
  const [topManga, setTopManga] = useState<MangaItem[]>(profile.topManga);
  const [status, setStatus] = useState("");

  const candidates = useMemo(() => {
    const map = new Map<string, MangaItem>();
    for (const item of [...bookmarks, ...catalogItems]) {
      if (!map.has(item.id)) map.set(item.id, item);
    }
    return Array.from(map.values());
  }, [bookmarks, catalogItems]);

  const wordCount = countWords(bio);
  const avatarSrc = safeAvatarUrl(avatarDataUrl) || FALLBACK_ICON;

  function handleAvatarChange(e: ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    if (!file) return;
    if (!file.type.startsWith("image/")) {
      setStatus("Pilih file gambar (JPG, PNG, atau WebP).");
      return;
    }
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === "string") {
        setAvatarDataUrl(safeAvatarUrl(reader.result));
        setStatus("Foto profil siap disimpan.");
      }
    };
    reader.readAsDataURL(file);
  }

  function toggleTopManga(item: MangaItem) {
    setTopManga((prev) => {
      if (prev.some((m) => m.id === item.id)) {
        return prev.filter((m) => m.id !== item.id);
      }
      if (prev.length >= 3) {
        setStatus("Maksimal 3 komik untuk Top 3 favorit.");
        return prev;
      }
      setStatus("");
      return [...prev, item];
    });
  }

  function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    onSaveProfile({
      displayName: displayName.trim(),
      bio: trimToMaxWords(bio, 120).trim(),
      avatarDataUrl,
      topManga: topManga.slice(0, 3),
    });
    setStatus("Profil berhasil disimpan.");
  }

  return (
    <section className="glass panel" aria-label="Profil pembaca">
      <div className="profile-header">
        <img className="avatar" src={avatarSrc} alt="Foto profil" />
        <div>
          <h2 style={{ margin: "0 0 6px" }}>{displayName.trim() || "Pembaca MangaKula"}</h2>
          <label className="btn btn-secondary btn-compact" style={{ display: "inline-flex", alignItems: "center" }}>
            Ubah Foto Profil
            <input
              type="file"
              accept="image/jpeg,image/png,image/webp"
              onChange={handleAvatarChange}
              hidden
            />
          </label>
        </div>
      </div>

      <form className="panel" style={{ padding: 0 }} onSubmit={handleSubmit}>
        <div>
          <label htmlFor="profile-name" className="status-text" style={{ display: "block", marginBottom: 6 }}>
            Nama Tampilan
          </label>
          <input
            id="profile-name"
            className="input"
            style={{ width: "100%" }}
            type="text"
            maxLength={60}
            value={displayName}
            onChange={(e) => setDisplayName(e.target.value)}
            placeholder="Nama pembaca..."
          />
        </div>

        <div>
          <label htmlFor="profile-bio" className="status-text" style={{ display: "block", marginBottom: 6 }}>
            Tentang Diriku ({wordCount}/120 kata)
          </label>
          <textarea
            id="profile-bio"
            className="input"
            value={bio}
            onChange={(e) => setBio(trimToMaxWords(e.target.value, 120))}
            placeholder="Ceritakan selera komikmu maksimal 120 kata..."
          />
        </div>

        <div>
          <h3 style={{ margin: "0 0 8px", fontSize: "1rem" }}>Top 3 Manga / Komik ({topManga.length}/3)</h3>
          <div className="top3-grid">
            {[0, 1, 2].map((index) => {
              const entry = topManga[index];
              if (!entry) {
                return (
                  <div key={index} className="top3-slot">
                    <span className="badge badge-subtle">#{index + 1}</span>
                    <span className="status-text" style={{ margin: 0 }}>Slot kosong</span>
                  </div>
                );
              }
              return (
                <div key={entry.id} className="top3-slot">
                  <img
                    className="top3-thumb"
                    src={safeHttpsUrl(entry.coverUrl) || FALLBACK_ICON}
                    alt={entry.title}
                  />
                  <div style={{ minWidth: 0, flex: 1 }}>
                    <div className="card-title">{entry.title}</div>
                    <button
                      type="button"
                      className="btn btn-secondary btn-compact"
                      style={{ marginTop: 6 }}
                      onClick={() => toggleTopManga(entry)}
                    >
                      Hapus
                    </button>
                  </div>
                </div>
              );
            })}
          </div>

          {candidates.length > 0 ? (
            <div style={{ marginTop: 12 }}>
              <p className="status-text" style={{ marginBottom: 8 }}>
                Pilih dari bookmark atau katalog terbaru:
              </p>
              <div className="picker-list">
                {candidates.slice(0, 12).map((item) => {
                  const selected = topManga.some((m) => m.id === item.id);
                  return (
                    <button
                      key={item.id}
                      type="button"
                      className={selected ? "chip active" : "chip"}
                      onClick={() => toggleTopManga(item)}
                    >
                      {selected ? "✓ " : "+ "}
                      {item.title}
                    </button>
                  );
                })}
              </div>
            </div>
          ) : null}
        </div>

        <button className="btn" type="submit">
          Simpan Profil
        </button>
        {status ? <p className="status-text" style={{ margin: 0 }}>{status}</p> : null}
      </form>
    </section>
  );
}
