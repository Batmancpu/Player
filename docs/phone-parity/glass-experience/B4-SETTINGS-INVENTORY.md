# B4 settings and sheet inventory

The existing settings entry is the profile menu's Account Settings action. All routes retain their existing data handlers and storage formats. Glass and legacy paths share the same settings content.

| Route | Existing owner and persisted data |
| --- | --- |
| Profile | Cinema profile store, avatar and display name |
| Appearance | PlayerUiSettingsStore, `glass_enabled`, `appearance_v1`, `appearance_preset:` |
| Playback | PlayerUiSettingsStore, `playback_speed_default_v1`, `autoplay_verified_episodes_v1`, framing and decoder recovery defaults and scoped overrides, double-tap steps |
| Trailers | PlayerUiSettingsStore, `online_trailer_previews_v1`; existing network consent |
| Audio & Subtitles | PlayerUiSettingsStore, audio/subtitle language defaults and title/edition overrides, caption style, size, padding and delay |
| Library & Files | SAF folder grant and library state; folder selection, scan and forget |
| IMDb ratings | Existing ratings settings and consent store |
| Hidden Titles | Library database hidden-title records and restore |
| Storage | Generated cache settings and existing scoped cache grant |
| Backup & Restore | Portable backup document operations and existing validation |
| Diagnostics & Privacy | Existing diagnostics, privacy and preview protection controls |
| About & Updates | Existing update and version information |
| Open Replay | Existing replay navigation |

Sheet owners retain the existing callbacks and data. Synopsis, cast/person, edition and secondary actions use the shared root-hosted sheet when available. Separate-window and disabled-glass paths keep their existing presentations. Settings and appearance navigation preserve the root scroll position and return from the appearance editor to its parent.
