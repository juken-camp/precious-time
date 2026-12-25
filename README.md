# TIME.

日英対応の時間体験アプリ。Web版は python -m http.server 8000 --directory src/main/assets で起動。Python Playwright と Chromium がある環境では python smoke.py で動作確認できます。

Android 10+ • JDK 17 • Gradle 8.9 • Android SDK 35. Run gradle assembleDebug, then install the debug APK and grant Usage Access from Phone.

UsageEvents are queried for up to 30 days on first grant, limited by device retention (typically days). Daily summaries stay in private preferences until app data is cleared. JobScheduler requests collection every six hours. Job requests persist across reboots. Reopen after force stop. Missing events, split screen and time changes can distort estimates. Wakes and unlocks are separate from physical pickups. No internet permission. Web builds have no OS usage access.
