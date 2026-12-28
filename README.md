# Scrollsitter

Android app that helps people watch fewer short videos.

**Status: counting prototype.** It only counts YouTube Shorts. The count is kept in memory.

## Run it

Open the folder in Android Studio, connect a phone and press Run, or:

```
gradlew.bat installDebug
```

Then tap **Open Accessibility settings** and turn on Scrollsitter. If Android says the setting is
restricted (Android 13+, APK opened from a file), open App info > ⋮ > **Allow restricted settings**.

## Phone test

Tap **Reset count** before each check. A small message shows the new count each time one is added.

| # | Do this | Expected |
|---|---|---|
| 1 | Open Shorts, swipe through 10 videos in total | 10 |
| 2 | Pause and resume, let one loop twice | +0 |
| 3 | On the **first** Short, open, scroll and close comments | +0 |
| 4 | On a later Short, do the same | +0 |
| 5 | Drag halfway to the next Short and let go so it snaps back | +0 |
| 6 | Swipe back to the previous Short | +0 |
| 7 | Switch to another app and return to the same Short | +0 |
| 8 | Scroll YouTube Home and play a normal video, also full screen | +0 |
| 9 | Open a single Short from Home or search | +1 |
| 10 | Swipe quickly through 10 | 10, or close |

If anything is wrong, tap **Copy test report** straight after the failed check.

## Fixing detection

View IDs live in `detect/DetectionRules.kt`. A new app needs one more `ShortsDetector` class, plus its
package name in `res/xml/shorts_watch_service.xml`.

Detection must never read text or content descriptions.
