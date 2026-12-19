export function HeroBanner() {
  return (
    <header className="glass hero">
      <img
        className="hero-bg"
        src="/assets/aistudio/image_1a57f076.png"
        alt="Banner MangaKula"
      />
      <div className="hero-scrim" />
      <div className="hero-content">
        <div className="brand-row">
          <h1 className="brand-title">MangaKula</h1>
          <span className="badge">MangaDex v5 • Liquid Glass</span>
        </div>
        <p className="brand-sub">
          Jelajahi komikmu dengan Mangakula marathon dari pagi sampe lupa mandi
        </p>
      </div>
    </header>
  );
}
