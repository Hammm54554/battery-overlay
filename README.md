# بطارية عائمة — floating battery icon

Small Android app that draws a battery indicator over other apps: a tiny pill
with the real percentage and charging state, and a little character hanging
from it that swings, climbs while charging and droops when low.

- Overlay window (`SYSTEM_ALERT_WINDOW`), draggable, position remembered.
- Foreground service with a low-priority ongoing notification so Android keeps it alive.
- Battery read from the `ACTION_BATTERY_CHANGED` broadcast — no polling, no wake locks.
- First-run screen opens the overlay permission and the battery-optimisation exemption.
- Arabic, RTL. No ads, no network permission, no analytics.

## Build

Every push to `main` builds a signed APK in GitHub Actions and attaches it to a
release: `dist/battery-overlay.apk` / the release asset.

Locally: `gradle assembleRelease` (AGP 8.5.2, Gradle 8.7, JDK 17).

## Signing

`battery.jks` is committed so every build shares one signature and updates
install over each other. Alias `battery`, store/key password `battery2026`,
SHA-1 `C4:12:A1:EB:0C:22:C6:C0:D9:86:F9:22:0B:8E:2B:45:BD:15:03:E7`.
It is a utility-app key for sideloading and the Play upload path later; rotate
it and keep the new one in the Instinct vault before the first Play upload.

## Limits

- It cannot replace the system status-bar battery icon; that needs root. This is
  an overlay drawn on top of the screen.
- Some OEM skins (MIUI, ColorOS) kill background services more aggressively; the
  battery-optimisation exemption in the app is what keeps it running.
