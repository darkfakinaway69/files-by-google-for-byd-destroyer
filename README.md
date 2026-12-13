# Files by Google for BYD Destroyer

[Morphe](https://morphe.software) patches for **Files by Google** on **BYD head units** (DiLink, Android 10), made for
cars without Google services.

[![ko-fi](https://ko-fi.com/img/githubbutton_sm.svg)](https://ko-fi.com/darkfakinaway69)

## Install

1. Install [MicroG-RE](https://github.com/MorpheApp/MicroG-RE).
2. Download **Files by Google 1.13458.1032388827.0-release** (arm64-v8a, nodpi)
   [from APKMirror](https://www.apkmirror.com/apk/google-inc/files-go/files-by-google-1-13458-1032388827-0-release-release/files-by-google-1-13458-1032388827-0-release-13-android-apk-download/).
3. In Morphe Manager, add this patch source: `https://github.com/darkfakinaway69/files-by-google-for-byd-destroyer`
4. Patch Files by Google with **MicroG-RE support** and **USB drives**, plus any optional patch you want.
5. Patch settings are in Files: **Settings → Morphe BYD Settings** (just above About).

**Betas** (new patches to try first, now **Two panes**): turn on prereleases for this source in Morphe Manager.
Betas may have bugs: report them with a [Patch log](#patch-log).

## Patches

| Patch | What it does |
|---|---|
| MicroG-RE support | Runs Files without Google Play services, using MicroG-RE. Replaces the original app (uninstall it first if Android refuses). |
| USB drives | Files only shows USB drives on Android 12 and newer: this makes them show on the head unit's Android 10, under **USB storage**, so you can install APKs and copy files from them. Files asks once for access to the drive. To eject, use the car's settings or unplug it. |
| Disable Recents | Optional. Removes the Recents row from the Browse screen (and from the Two panes folder pane). |
| Disable Quick Share | Optional. Removes Quick Share: the Receive button on the home screen and the Quick Share entries in the folders' menus. |
| Disable Safe folder | Optional. Removes Safe folder from Browse, Settings and the menus. Files already in it stay there: move them out first. |
| Display size | Makes Files' text and buttons larger or smaller, for Files only: **Settings → Morphe BYD Settings → Display size**. |
| Two panes | **Beta.** Files only shows its wide-screen layout (home beside a folder) on Android 12L and newer: this brings it to Android 12 and older. Categories, Internal storage and Other storage open in the folder pane. Folders on the right or the left, or off: **Settings → Morphe BYD Settings → Two panes**. |
| Patch log | **For the developer only: don't select it** unless asked. Adds a "Files log" icon to record a log. |

How each patch works and its limits: [docs/DETAILS.md](docs/DETAILS.md).

## App version

| App | Package | Version | Android |
|---|---|---|---|
| Files by Google | `com.google.android.apps.nbu.files` | **1.13458.1032388827.0-release** (arm64-v8a, nodpi) | 10 or newer |

Only this version is supported: Morphe Manager offers no other.

## Patch log

Only when the developer asks for a log: open the **Files log** icon, turn on **Recording**, reopen Files and do what
goes wrong, then open the icon again to **View**, **Save** or **Share** the log. Turn it off when done.

## Related

- Google Maps Automotive, YouTube Music and Spotify patches: [google-maps-automotive-for-byd-destroyer](https://github.com/darkfakinaway69/google-maps-automotive-for-byd-destroyer)
- [BYD Destroyer Assistant](https://github.com/darkfakinaway69/BYD-Destroyer-Assistant)

## License

GPLv3: see [LICENSE](LICENSE) and [NOTICE](NOTICE). Not affiliated with Morphe, Google or BYD.
