import express, { Request, Response } from "express";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { GoogleGenAI } from "@google/genai";

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const app = express();
const PORT = Number(process.env.PORT) || 3000;
const MANGADEX_ORIGIN = "https://api.mangadex.org";
const ALLOWED_MANGADEX_PREFIXES = ["/manga", "/at-home/server/"];

app.use(express.json({ limit: "64kb" }));

const rootDir = __dirname;
const distDir = path.join(rootDir, "dist");
const publicDir = path.join(rootDir, "public");
const distIndex = path.join(distDir, "index.html");
const rootIndex = path.join(rootDir, "index.html");

if (fs.existsSync(distDir)) {
  app.use(express.static(distDir));
}
app.use(express.static(publicDir));

app.get("/api/health", (_req: Request, res: Response) => {
  res.json({
    ok: true,
    app: "MangaKula",
    geminiConfigured: Boolean(process.env.GEMINI_API_KEY?.trim()),
  });
});

// Server-side only Gemini endpoint — client code never holds API keys or reads environment variables
app.post("/api/gemini", async (req: Request, res: Response) => {
  const apiKey = process.env.GEMINI_API_KEY?.trim();
  if (!apiKey) {
    res.status(503).json({
      error: "GEMINI_API_KEY belum dikonfigurasi di environment server.",
    });
    return;
  }

  const rawPrompt = typeof req.body?.prompt === "string" ? req.body.prompt.trim() : "";
  if (!rawPrompt || rawPrompt.length > 2000) {
    res.status(400).json({
      error: "Prompt wajib diisi dan maksimal 2000 karakter.",
    });
    return;
  }

  try {
    const ai = new GoogleGenAI({ apiKey });
    const response = await ai.models.generateContent({
      model: "gemini-2.5-flash",
      contents: rawPrompt,
      config: {
        systemInstruction:
          "Kamu adalah asisten rekomendasi komik manga untuk aplikasi MangaKula. Jawab singkat, ramah, dan dalam bahasa Indonesia.",
      },
    });
    res.json({ text: response.text ?? "" });
  } catch (err) {
    console.error("[MangaKula /api/gemini] error:", err);
    res.status(502).json({ error: "Gagal menghubungi layanan Gemini dari server." });
  }
});

// Allowlisted proxy to MangaDex API v5 to avoid browser CORS & restrict outbound targets
app.get("/api/mangadex/*", async (req: Request, res: Response) => {
  const subpath = `/${(req.params as Record<string, string>)[0] ?? ""}`;
  if (
    subpath.includes("..") ||
    subpath.includes("\\") ||
    !ALLOWED_MANGADEX_PREFIXES.some((prefix) => subpath.startsWith(prefix))
  ) {
    res.status(400).json({ error: "Endpoint MangaDex tidak diizinkan." });
    return;
  }

  try {
    const targetUrl = new URL(subpath, MANGADEX_ORIGIN);
    const queryIndex = req.originalUrl.indexOf("?");
    if (queryIndex !== -1) {
      targetUrl.search = req.originalUrl.slice(queryIndex);
    }

    if (targetUrl.origin !== MANGADEX_ORIGIN) {
      res.status(400).json({ error: "Origin tidak valid." });
      return;
    }

    const upstream = await fetch(targetUrl.toString(), {
      headers: {
        "User-Agent": "MangaKula/1.0 (AppMint Web Edition)",
        Accept: "application/json",
      },
    });

    const data = await upstream.text();
    res
      .status(upstream.status)
      .type(upstream.headers.get("content-type") || "application/json")
      .send(data);
  } catch (err) {
    console.error("[MangaKula /api/mangadex] error:", err);
    res.status(502).json({ error: "Gagal terhubung ke server MangaDex." });
  }
});

app.get("*", (_req: Request, res: Response) => {
  res.sendFile(fs.existsSync(distIndex) ? distIndex : rootIndex);
});

app.listen(PORT, "0.0.0.0", () => {
  console.log(`MangaKula server listening on http://0.0.0.0:${PORT}`);
});
