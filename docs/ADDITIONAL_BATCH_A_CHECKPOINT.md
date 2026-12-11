# Additional Batch A — static hero engineering checkpoint

2026-12-11. Supplementary A01–A05; original requirements and issue #9 preserved. Baseline main aadf150c7a6c786dee4120b937de25fb99ff93e0; production 608bca6f34e1aee3dcea248c8b1b726683adcc8d; v0.1.526, CI #526 (48828658093), verified successful.

- A01 / N01–N04 / V05: distinct tall hero poster route; exact local association retained. Header-only probes for up to 8 candidates, 4 directories, 16 title files on IO; prefer portrait local width >=480px, then existing approved listing poster, remaining local matches, then existing video-frame fallback. Check decoded orientation before displaying hero poster; horizontal roles retained. Thresholds and budgets are initial engineering choices. EXIF, remote decode and edge cases need runtime verification.
- A02/A03 / G25–G26 / V05/V09: both heroes use source shader; shared replaceable artwork slot, earlier lower runout, 46dp radius parameter, normalized 13 taps; restrained contrast/fade into existing page color, localized white text shadows; stronger reduced-blur/older API fallback. No claim of exact optical or performance fidelity.
- A04 / G18–G20: mask falloff across full existing band, extent and real inset retained, reduced hero-only status tint and Home header gradient, edge enabled at hero top. Bright/cutout glyph acceptance pending.
- A05: separate replaceable background and foreground; no trailer discovery, streaming, playback or Watch Trailer action.

Owner photographs unavailable here; no private images or library information published. Source findings confirmed, controlled actual pixels not yet measured. JVM/source tests and optional synthetic paired raw/filtered Android fixture added; no local Android SDK; exact push CI pending. Simplified CI policy and signing unchanged. Next verify push, inspect optional fixture where available, publish using existing signing gate only after engineering verification.
