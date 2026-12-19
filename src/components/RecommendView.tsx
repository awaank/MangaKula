import { useState, type FormEvent } from "react";
import { askGeminiRecommendation } from "../api";

export function RecommendView() {
  const [prompt, setPrompt] = useState("");
  const [output, setOutput] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const trimmed = prompt.trim();
    if (!trimmed) {
      setError("Tulis genre atau suasana komik yang kamu cari dulu.");
      return;
    }
    setLoading(true);
    setError(null);
    setOutput("");
    try {
      const text = await askGeminiRecommendation(trimmed);
      setOutput(text || "(Tidak ada balasan dari server.)");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Gagal menghubungi endpoint /api/gemini.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="glass panel" aria-label="Rekomendasi komik">
      <div>
        <h2 style={{ margin: "0 0 6px" }}>Rekomendasi Komik</h2>
        <p className="status-text" style={{ margin: 0 }}>
          Seluruh permintaan dikirim ke endpoint server <code>POST /api/gemini</code> tanpa
          menyimpan atau membaca kunci rahasia di sisi klien.
        </p>
      </div>

      <form className="panel" style={{ padding: 0 }} onSubmit={handleSubmit}>
        <textarea
          className="input"
          value={prompt}
          onChange={(e) => setPrompt(e.target.value)}
          maxLength={2000}
          placeholder="Contoh: Rekomendasikan 3 manga action gelap atau fantasy yang cocok buat marathon malam..."
          aria-label="Permintaan rekomendasi komik"
        />
        <button className="btn" type="submit" disabled={loading}>
          {loading ? "Meminta rekomendasi..." : "Minta Rekomendasi"}
        </button>
      </form>

      {error ? (
        <div className="error-box" role="alert">
          {error}
        </div>
      ) : null}

      {output ? <p className="gemini-response">{output}</p> : null}
    </section>
  );
}
