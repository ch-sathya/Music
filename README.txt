Enma for Android
================
An independent GPLv3 fork of VIVI Music by Vividh P Ashokan and contributors.
Upstream https://github.com/vivizzz007/vivi-music
Revision 2f05bf4718edf73d629b50c5cb1a451fac19b0db
Modified 2026-12-16. See LICENSE for redistribution terms.

Enma adds a separate app identity (app.enma.music, with .debug for debug
builds), adaptive icon, Material palette and welcome branding. Backup and
diagnostic files use Download/Enma. Upstream release checks are disabled.
Credits and original Kotlin namespaces are retained. External integrations
may reference upstream servers. The app includes its privacy notice locally.

Build
-----
Use Android Studio with JDK 21, SDK Platform 37.0 and Build Tools 36.0.0.
Open this folder and select the universalFossDebug variant, or set
ANDROID_HOME and run from the root of the extracted project

    bash gradlew :app:assembleUniversalFossDebug --no-configuration-cache

On Windows use gradlew.bat instead of bash gradlew.
The APK is written under app/build/outputs/apk/. This is a development
build. Keep the same signing key when installing updates.
The included GitHub Actions workflow can also be run manually after
publishing the source to a GitHub repository with Actions enabled.

Network access is required to resolve dependencies. Streaming availability
depends on third-party services. For Last.fm, provide your own LASTFM_API_KEY
and LASTFM_SECRET environment variables at build time. Values compiled into
mobile apps can be extracted. Do not use private server credentials.

The separate Enma.html file is a standalone local browser player. It
generates five short tracks offline and imports local audio for the current
session. It does not connect to YouTube or share data with Android.

Release 7.0.5
-------------
For a signed release, set ENMA_KEYSTORE to the absolute path of your private
keystore and provide KEY_ALIAS, STORE_PASSWORD and KEY_PASSWORD in the build
environment. Keep a secure backup of the key outside Git. Run

    bash gradlew :app:assembleUniversalFossRelease --no-configuration-cache

Verify the signer before distributing an APK. Without the release keystore
the development fallback uses the local debug key. The manual Actions job
builds the separate debug package only.
