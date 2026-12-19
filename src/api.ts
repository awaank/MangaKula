import type { MangaItem } from "./types";

interface MangaDexTagDto {
  attributes?: {
    name?: Record<string, string>;
    group?: string;
  };
}

interface MangaDexRelationshipDto {
  type?: string;
  attributes?: {
    fileName?: string;
  };
}

interface MangaDexMangaDto {
  id: string;
  attributes?: {
    title?: Record<string, string>;
    description?: Record<string, string>;
    originalLanguage?: string;
    tags?: MangaDexTagDto[];
  };
  relationships?: MangaDexRelationshipDto[];
}

interface MangaDexListResponse {
  data?: MangaDexMangaDto[];
}

export interface SearchMangaParams {
  query: string;
  originalLanguage: string;
  chapterLanguage: string;
  genreId: string;
}

export async function fetchMangaList(params: SearchMangaParams): Promise<MangaItem[]> {
  const search = new URLSearchParams();
  search.set("limit", "24");
  search.append("includes[]", "cover_art");
  search.set("order[followedCount]", "desc");
  search.set("hasAvailableChapters", "true");

  if (params.query.trim()) search.set("title", params.query.trim());
  if (params.originalLanguage) search.append("originalLanguage[]", params.originalLanguage);
  if (params.chapterLanguage) {
    search.append("availableTranslatedLanguage[]", params.chapterLanguage);
  }
  if (params.genreId) search.append("includedTags[]", params.genreId);

  const res = await fetch(`/api/mangadex/manga?${search.toString()}`);
  if (!res.ok) {
    throw new Error(`HTTP ${res.status}`);
  }

  const json = (await res.json()) as MangaDexListResponse;
  const rows = Array.isArray(json.data) ? json.data : [];

  return rows.map((dto) => {
    const titles = dto.attributes?.title ?? {};
    const title =
      titles.id ?? titles.en ?? titles["ja-ro"] ?? Object.values(titles)[0] ?? "Tanpa Judul";
    const coverRel = (dto.relationships ?? []).find((rel) => rel.type === "cover_art");
    const fileName = coverRel?.attributes?.fileName;
    const coverUrl = fileName
      ? `https://uploads.mangadex.org/covers/${encodeURIComponent(dto.id)}/${encodeURIComponent(fileName)}.512.jpg`
      : "";
    const genres = (dto.attributes?.tags ?? [])
      .filter((tag) => tag.attributes?.group === "genre")
      .map((tag) => tag.attributes?.name?.en ?? "")
      .filter(Boolean)
      .slice(0, 3);
    const descMap = dto.attributes?.description ?? {};
    const description = descMap.id ?? descMap.en ?? Object.values(descMap)[0] ?? "";

    return {
      id: dto.id,
      title,
      originalLanguage: dto.attributes?.originalLanguage ?? "ja",
      coverUrl,
      genres,
      description,
    };
  });
}

export async function askGeminiRecommendation(prompt: string): Promise<string> {
  const res = await fetch("/api/gemini", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ prompt }),
  });

  const data = (await res.json().catch(() => ({}))) as { text?: string; error?: string };
  if (!res.ok) {
    throw new Error(data.error ?? "Gagal meminta rekomendasi dari server.");
  }
  return data.text ?? "";
}
