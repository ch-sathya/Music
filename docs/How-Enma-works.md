# How Enma works

Enma is an Android client. Online search, playback and lyrics use different services. This means a song can appear in search even if its audio is unavailable, and a playing song can still have no lyrics. The standalone HTML player operates separately and makes none of these API calls.

```mermaid
flowchart TD
    Q[Search] --> Y[YouTube Music catalog]
    Y --> T[Track ID and metadata]
    T --> A{Audio cached?}
    A -- Yes --> P[Media3 player]
    A -- No --> U[Resolve stream URL]
    U --> P
    T --> L{Saved lyrics?}
    L -- Yes --> D[Lyrics view]
    L -- No --> R[Ask enabled providers]
    R --> S[Rank by timing and preferences]
    S --> DB[Save result in Room]
    DB --> D
    P -- Playback position --> D
```

## From a search to a playing song

1. **Find a song.** [OnlineSearchViewModel](../app/src/main/kotlin/com/music/vivi/viewmodels/OnlineSearchViewModel.kt) asks for a search summary or results for a category. [InnerTube](../innertube/src/main/kotlin/com/music/innertube/InnerTube.kt) sends a POST request to the YouTube Music search endpoint at `music.youtube.com/youtubei/v1/search`. It includes the query, client context and optional filter or continuation token. The app parses the response into songs, albums, playlists and artists. This is an unofficial interface and may change.
2. **Resolve the track.** The queue stores a media ID and metadata. [MusicService](../app/src/main/kotlin/com/music/vivi/playback/MusicService.kt) checks downloaded audio, its playback cache and unexpired stream URLs before requesting a new URL. [YTPlayerUtils](../app/src/main/kotlin/com/music/vivi/utils/YTPlayerUtils.kt) uses audio quality and network information to resolve playback. With optional JioSaavn streaming enabled, it tries to match the recording there first and falls back to YouTube.
3. **Play audio.** Android Media3 ExoPlayer reads audio in chunks. Enma can prepare the next track while the current one plays. The service also handles background playback, notification controls and the queue. Stream URLs expire, so a saved library item alone does not guarantee offline playback.

## How a lyric is chosen

[MusicService](../app/src/main/kotlin/com/music/vivi/playback/MusicService.kt) and the [player](../app/src/main/kotlin/com/music/vivi/ui/player/Player.kt) look for lyrics in the local Room database. [LyricsHelper](../app/src/main/kotlin/com/music/vivi/lyrics/LyricsHelper.kt) can reuse a recent result in memory and share an in-flight lookup for the same track.

When a network lookup is needed, the app loads the provider order and settings. Providers use different subsets of the video ID, title, artists, album and duration. The app does not need to send the audio itself for this lookup.

| Source | Lookup |
| --- | --- |
| [Bini Lyrics](../app/src/main/kotlin/com/music/vivi/lyrics/BiniLyricsProvider.kt) | Queries song metadata at `lyrics-api.binimum.org/getLyrics`. When Bini and LrcRed are both enabled, Enma can obtain an ISRC, an identifier for a specific recording. |
| [LrcRed](../app/src/main/kotlin/com/music/vivi/lyrics/LrcRedLyricsProvider.kt) | Tries timed text for the ISRC, or searches `lrc.red/search.json` and matches a recording. Converts TTML timing into lyric timestamps. |
| [LRCLIB](../lyricsProvider/src/main/kotlin/com/music/lrclib/LrcLib.kt) | Queries `lrclib.net/api/search` and compares metadata and duration to distinguish versions of the same song. |
| [YouTube Music](../app/src/main/kotlin/com/music/vivi/lyrics/YouTubeLyricsProvider.kt) | Uses the track's video ID to find its lyrics page. A separate subtitle provider can request the video's transcript. |
| [Genius](../app/src/main/kotlin/com/music/vivi/lyrics/GeniusLyricsProvider.kt) | Provides a plain-text fallback when automatic lookup finds nothing else and Genius is enabled. |

The [provider registry](../app/src/main/kotlin/com/music/vivi/lyrics/LyricsProviderRegistry.kt) lists all 14 adapters. Availability varies by track and service. YouTube Subtitle is a separate source that is always enabled in its adapter, independent of the YouTube Music lyrics switch.

**Automatic lookup** runs the eligible non-Genius requests concurrently. With **Prioritize sync accuracy** on, Enma prefers word timing, then line timing, then plain text. Provider order breaks ties. With it off, the preferred provider has priority. Enma limits how long it waits for alternatives, so a slower response can miss the selection window.

**Manual search** requests fresh alternatives from up to four providers at once. Results appear as they arrive. Cancelling the search stops updates to that result list. Selecting a result saves it for the track. Refreshing no longer deletes a saved result before a replacement arrives.

## A real lookup

In a sample search for Coldplay’s **Yellow**, Bini Lyrics and LrcRed both returned recording ID `GBAYE1600170`. The corresponding [LrcRed timed-text file](https://lrc.red/s/GBAYE1600170.ttml) contained 38 timed paragraphs and 203 timed spans at the time of the check. LRCLIB returned several different matches. This illustrates why searching only by song title can select a different recording. Results can change over time.

## What the label means

[LyricsUtils](../app/src/main/kotlin/com/music/vivi/lyrics/LyricsUtils.kt) reads timestamps and the [lyrics screen](../app/src/main/kotlin/com/music/vivi/ui/component/Lyrics.kt) follows the playback position. A label such as **LrcRed · Word sync** identifies both the source and timing available.

| Label | Example input | Effect |
| --- | --- | --- |
| Word sync | `[00:05.00]<00:05.00>First <00:05.50>light` | Words can highlight individually. |
| Line sync | `[00:05.00]First light` | The whole line follows playback. |
| Plain text | `First light` | No timestamps are available. |

To adjust the mix of sources, open **Settings → Content → Lyrics**. If the wrong recording was matched, use manual search to choose another version. If all lines are early or late by a similar amount, adjust the lyrics offset. A failed lookup can be retried. Previously saved text can remain visible after a provider is disabled.

## Privacy and testing

Search queries go to the catalog service. Multiple lyric providers can receive song metadata in parallel. Account sessions, optional integrations and online translation have separate data flows. See the [in-app privacy notice](../app/src/main/assets/enma_privacy.txt). Never include session cookies, signing passwords or API credentials in issue reports.

The parser tests use local examples. They can verify timing classification even when external services are unavailable. Provider coverage and live playback still depend on connectivity, region, service changes and the particular recording.
