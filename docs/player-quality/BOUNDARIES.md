# Player quality boundaries

Quality work supplies content and action state to the existing renderers. Mango remains pinned. Water is read-only and integration requires separate approval.

| Source | Action or state | Current owner | Back or focus owner | Future Water family |
|---|---|---|---|---|
| Cinema.kt | Detail Play, edition, poster and information actions | Detail route and listing state | Detail route and existing sheet | Button, action sheet |
| CinemaPresentation.kt | Home title and preview eligibility | Settled page and selected title | Home route | Navigation scaffold |
| CinemaDock.kt / MangoCinemaDock.kt | Destination selection | Existing navigation state | Dock and route | Navigation bar |
| CinemaSettingsControls.kt | Persisted settings | Settings store | Settings route and existing controls | Preference, switch, slider |
| CinemaEditionPicker.kt | Select a local copy | Edition store | Existing picker | Action sheet |
| EpisodeCard.kt | Episode display and opening | Verified episode selection | Detail route | Button |
| PlayerTrackSelectionSheet.kt | Audio and caption selection | Playback session | Existing sheet | Bottom sheet |
| LocalPlayerScreen.kt | Seek, playback and Back | Playback controller and existing chrome | Topmost playback layer | Toolbar, progress view |
| OnlineTrailerPanel.kt / OwnedTrailerHero.kt | Preview lifetime | Preview coordinator and incident evidence | Route visibility and foreground | Content surface only |

Review the source for semantic IDs and accessibility alternatives when exercising each journey. Existing test IDs and gestures remain owned by the current renderers. The table records ownership and does not authorize a migration.

The [IMDb dataset terms](https://data.imdb.com/non-commercial-datasets/) permit personal local copies subject to their terms. The [YouTube embedded-player requirements](https://developers.google.com/youtube/terms/required-minimum-functionality) require visible playback and client identification. Preview consent remains explicit and session-bound.
