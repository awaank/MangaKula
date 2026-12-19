import type { MangaItem, UserProfile } from "../types";

export const BOOKMARKS_KEY = "mangakula_bookmarks";
export const PROFILE_KEY = "mangakula_profile";
export const FALLBACK_ICON = "/assets/aistudio/Gemini_Generated_Image__1__c6370e2e.jpeg";

export function safeHttpsUrl(raw: unknown): string {
  if (typeof raw !== "string") return "";
  if (raw.startsWith("https://") || raw.startsWith("/")) return raw;
  return "";
}

export function safeAvatarUrl(raw: unknown): string {
  if (typeof raw !== "string") return "";
  if (/^data:image\/(jpeg|png|webp);base64,[A-Za-z0-9+/=]+$/.test(raw)) return raw;
  return safeHttpsUrl(raw);
}

export function countWords(text: string): number {
  const trimmed = text.trim();
  return trimmed ? trimmed.split(/\s+/).length : 0;
}

export function trimToMaxWords(text: string, maxWords = 120): string {
  const trimmed = text.trim();
  if (!trimmed) return "";
  const words = trimmed.split(/\s+/);
  return words.length <= maxWords ? text : words.slice(0, maxWords).join(" ");
}

export function loadBookmarks(): MangaItem[] {
  try {
    const raw = localStorage.getItem(BOOKMARKS_KEY);
    if (!raw) return [];
    const parsed: unknown = JSON.parse(raw);
    if (!Array.isArray(parsed)) return [];
    return parsed.filter(
      (item): item is MangaItem =>
        Boolean(item) &&
        typeof item === "object" &&
        typeof (item as MangaItem).id === "string" &&
        typeof (item as MangaItem).title === "string",
    );
  } catch {
    return [];
  }
}

export function saveBookmarks(items: MangaItem[]): void {
  try {
    localStorage.setItem(BOOKMARKS_KEY, JSON.stringify(items));
  } catch {
    // Ignore storage quota errors
  }
}

export function loadProfile(): UserProfile {
  try {
    const raw = localStorage.getItem(PROFILE_KEY);
    if (!raw) {
      return { displayName: "", bio: "", avatarDataUrl: "", topManga: [] };
    }
    const parsed = JSON.parse(raw) as Partial<UserProfile>;
    return {
      displayName: typeof parsed.displayName === "string" ? parsed.displayName : "",
      bio: typeof parsed.bio === "string" ? parsed.bio : "",
      avatarDataUrl: safeAvatarUrl(parsed.avatarDataUrl),
      topManga: Array.isArray(parsed.topManga) ? parsed.topManga.slice(0, 3) : [],
    };
  } catch {
    return { displayName: "", bio: "", avatarDataUrl: "", topManga: [] };
  }
}

export function saveProfile(profile: UserProfile): boolean {
  try {
    localStorage.setItem(
      PROFILE_KEY,
      JSON.stringify({
        ...profile,
        topManga: profile.topManga.slice(0, 3),
      }),
    );
    return true;
  } catch {
    return false;
  }
}
