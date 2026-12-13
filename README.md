# BYD Destroyer Files by Google Morphe patches

[Morphe](https://morphe.software) patches for **Files by Google** on **BYD head units** (DiLink, Android 10), made for
cars without Google services.

| Patch | What it does |
|---|---|
| [MicroG-RE support](#patches) | Runs without Google Play services, using MicroG-RE. |
| [USB drives](#patches) | Shows USB drives on Android 10 and 11 (BYD head units), and lets you install APKs and copy files from them. |
| [Disable Recents](#patches) | Removes the Recents row from the Browse screen. Off unless you select it. |
| [Disable Safe folder](#patches) | Removes Safe folder from Browse, Settings and the file menus. Off unless you select it. |
| [Patch log](#patch-log) | **For the developer only, don't select it.** |

How each patch works: [docs/DETAILS.md](docs/DETAILS.md).

## App version

| App | Package | Version | Android |
|---|---|---|---|
| Files by Google | `com.google.android.apps.nbu.files` | **1.13458.1032388827.0-release** (arm64-v8a) only: [download from APKMirror](https://www.apkmirror.com/apk/google-inc/files-go/files-by-google-1-13458-1032388827-0-release-release/files-by-google-1-13458-1032388827-0-release-android-apk-download/). Other versions are not supported. | 10 or newer |

## Installation

1. Install **MicroG-RE** ([MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)).
2. Download **Files by Google 1.13458.1032388827.0-release** (arm64-v8a) [from APKMirror](https://www.apkmirror.com/apk/google-inc/files-go/files-by-google-1-13458-1032388827-0-release-release/files-by-google-1-13458-1032388827-0-release-android-apk-download/). It's the only version
   the patches support; Morphe Manager offers no other.
3. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/byd-destroyer-files-google-morphe`
4. Patch Files by Google with **MicroG-RE support** and **USB drives**. **Disable Recents** and **Disable Safe folder**
   are optional: select them if you want them.

## Patches

- **MicroG-RE support**: runs without Google Play services. The patched app replaces the original (uninstall the
  original first if Android refuses).
- **USB drives**: the drive appears under **USB storage**; Files asks once for access to it. APKs on the drive install
  and files copy from it. To eject, use the car's settings or just unplug it.
- **Disable Recents**: the Browse screen no longer shows the Recents row of recently added and opened files.
- **Disable Safe folder**: no Safe folder card in Browse's Collections, no Safe folder row in Settings, and no "Move
  to Safe folder", "Move out of Safe folder" or "Show/Hide Safe folder" in the menus. Files already in Safe folder
  stay there: move them out before patching if you want them.

## Patch log

> **For the developer only. Don't select it** unless the developer asks you for a log.

It adds a **Files log** icon. Open it, tap **Recording**, reopen Files and do what goes wrong, then open the icon again
to **View**, **Save** or **Share** the log. Turn it off when done.

## Other apps

The Google Maps Automotive, YouTube Music and Spotify patches are in
[byd-destroyer-google-maps-music-morphe](https://github.com/darkfakinaway69/byd-destroyer-google-maps-music-morphe).

## License

GPLv3. See [LICENSE](LICENSE) and [NOTICE](NOTICE). Not affiliated with Morphe, Google or BYD.
