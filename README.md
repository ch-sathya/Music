<p align="center"><img src="docs/brand/enma.png" width="132" alt="Enma logo"></p>
<h1 align="center">Enma</h1>
<p align="center">An Android music player with offline downloads, playlists and synchronized lyrics.</p>
<p align="center"><a href="https://raw.githubusercontent.com/ch-sathya/Music/main/downloads/Enma.apk"><b>Download Enma 7.0.6</b></a> · <a href="docs/How-Enma-works.md">How it works</a> · <a href="docs/brand/enma.svg">Logo</a></p>

## What changed in 7.0.6

- See the lyric source and timing together, for example **LrcRed · Word sync**.
- Search up to four lyric providers at once. Repeated results from the same provider appear once.
- Keep saved lyrics when a refresh finds no replacement. Retry missing lyrics when returning to a track with lyrics enabled.
- Read improved Latin-script spellings for Arabic and Urdu lyrics, including the distinction between the Urdu words for sleep and one hundred.
- Recognize Enma by the new two-tone play symbol on the launcher, player, notifications and browser player.

## Install on Android

1. Download [Enma.apk](https://raw.githubusercontent.com/ch-sathya/Music/main/downloads/Enma.apk). The signed universal build supports Android 8.0 and later.
2. Open the downloaded APK from Files. If Android asks, grant installation permission only to a source you trust.
3. Choose **Update** over Enma 7.0.5 or **Install** for a new installation. The earlier debug package has a separate library. Preserve it before removing that app.

[APK checksum](downloads/Enma.apk.sha256) · [Build instructions and credits](README.txt) · [Privacy and terms](app/src/main/assets/enma_privacy.txt) · [GPLv3](LICENSE)

## Explore the project

[How Enma works](docs/How-Enma-works.md) traces search, playback, caching, API requests and how lyric results are ranked. Online features depend on third-party services.

The [standalone browser player](Enma.html) runs locally with five generated tracks and supports local audio files. Download the HTML file and open it in a browser.

Logo files are available as a [scalable icon](docs/brand/enma.svg), a [transparent mark](docs/brand/mark.svg) and a [1024 px PNG](docs/brand/enma.png).
