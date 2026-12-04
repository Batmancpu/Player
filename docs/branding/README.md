# brrPlayer brand assets

Approved 2026-12-04: amber glass clapperboard without a central play symbol.

- [Production artwork](../../app/src/main/res/drawable-nodpi/brrplayer_brand_mark.webp): transparent 256×256 WebP derived from the approved generated render; used by both launcher icon variants, startup and README. System masks are supported through a centered 24% inset on each edge.
- `mipmap-anydpi-v26` is the normal/round adaptive fallback; `mipmap-anydpi-v33` adds a monochrome layer for supported Android 13+ themed launchers. Light and night backplates use warm cream and espresso; the splash stays cinematic black.
- [Amber SVG](brrplayer-amber.svg), [light-background monochrome SVG](brrplayer-monochrome-light.svg), [dark-background monochrome SVG](brrplayer-monochrome-dark.svg): simplified editable alternatives for small marks and documentation; intentionally not pixel-identical to the glass raster. They are not bundled in the APK.
- [Archive](archive/): previous launcher foreground and source PNG; not referenced by current app resources.

Use the shared production artwork rather than duplicating it. Keep normal playback and navigation glyphs distinct from branding. No new permissions, dependencies or runtime glass effects are needed for the icon. Android build and actual launcher checks remain pending.
