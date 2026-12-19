export type TabId = "discover" | "favorites" | "recommend" | "profile";

export interface MangaItem {
  id: string;
  title: string;
  originalLanguage: string;
  coverUrl: string;
  genres: string[];
  description?: string;
}

export interface UserProfile {
  displayName: string;
  bio: string;
  avatarDataUrl: string;
  topManga: MangaItem[];
}

export interface GenreOption {
  id: string;
  label: string;
}

export const GENRE_OPTIONS: GenreOption[] = [
  { id: "", label: "Semua" },
  { id: "391b0423-d847-456f-aff0-8b0cfc03066b", label: "Action" },
  { id: "87cc87cd-a395-47af-b27a-93258283bbc6", label: "Adventure" },
  { id: "4d32cc48-9f00-4cca-9b5a-a839f0764984", label: "Comedy" },
  { id: "b9af3a63-f058-46de-a9a0-e0c13906197a", label: "Drama" },
  { id: "cdc58593-87dd-415e-bbc0-2ec27bf404cc", label: "Fantasy" },
  { id: "cdad7e68-1419-41dd-bdce-27753074a640", label: "Horror" },
  { id: "423e2eae-a7a2-4a8b-ac03-a8351469d713", label: "Romance" },
  { id: "256c8bd9-4904-4360-bf4f-508a76d67183", label: "Sci-Fi" },
  { id: "e5301a23-ebd9-49dd-a0cb-2add944c7fe9", label: "Slice of Life" },
];
