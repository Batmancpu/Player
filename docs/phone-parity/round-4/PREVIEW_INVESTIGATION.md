# Preview investigation

18 December 2026. Source review of the Round 3 coordinator, local companion
renderer, KinoCheck catalogue, YouTube WebView and durable exit evidence.

| Path | Disposition |
|---|---|
| Local companion | Existing muted, single-owner, first-frame and advancing-clock gate retained. No network. |
| Online autoplay | Contained. No automatic WebView is created on Home or Details. A historical native exit has no attributable trace proving that path safe. |
| Online manual | Explicit consent in Details opens the visible in-flow player. The catalogue must corroborate the exact public identity, type, language, trailer category and channel ID. No hidden preload. Protection prevents attempts while suspended. |
| External | Existing explicit YouTube link remains available when a catalogue link exists. |

KinoCheck documents public API access with a per-client daily limit and requires
source attribution. Its video resource provides channel IDs and optional resource
identity. A channel ID alone does not independently establish a studio's
ownership. We rely on the provider's curated official footage and reject missing
identity evidence. See https://api.kinocheck.com/ and
https://kinocheck.com/api-terms-of-use and https://kinocheck.com/contact .

YouTube requires client identification, a visible unobstructed player of at
least 200 by 200 CSS pixels and no overlays. The existing panel is separate from
the glass graph, retains provider controls and has a bounded startup and retry
path. See https://developers.google.com/youtube/terms/required-minimum-functionality
and https://developers.google.com/youtube/iframe_api_reference .

The provider can deny embedding, region access or playback. The panel records
bounded reason codes, releases on navigation and retains the external action.
An advancing playback clock on a real authorized title and a native crash
reproduction remain unverified. No native cause is established. The durable
exit record distinguishes process exits from renderer callbacks. Synthetic
recovery tests cannot establish historical causation.
