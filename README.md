# Scrollsitter

Android app that helps people watch fewer short videos.

It counts YouTube Shorts, shows the count while you watch, pauses at the daily limit you pick, and
suggests your own goal instead. Everything stays on the phone: the app has no internet permission.

**Status:** core features and setup are built. Billing and the Play Store material come next.

## Run it

Open the folder in Android Studio, connect a phone and press Run, or:

```
gradlew.bat installDebug
```

Then follow the setup screens. If Android says the setting is
restricted (Android 13+, APK opened from a file), open App info > ⋮ > **Allow restricted settings**.

## Tests

```
gradlew.bat testDebugUnitTest lintDebug
```

Pictures of each screen are saved to `app/build/screens`.

## Phone test

Set the limit to 5 first.

| # | Do this | Expected |
|---|---|---|
| 1 | Go through setup from a fresh install | Disclosure shows before Accessibility settings; the test count goes up |
| 2 | Watch 5 Shorts | Bubble shows 1 to 5, only in Shorts |
| 3 | Open Recents, another app, then YouTube Home while the bubble is up | Bubble goes away within a second |
| 4 | Swipe to the 6th Short | Shorts closes, pause screen shows your goal, count stays 5 |
| 5 | Tap **Back to YouTube**, play a normal video | Works as usual |
| 6 | Open Shorts again | Pauses again |
| 7 | Tap **5 more minutes**, reopen Shorts | Counts on past 5; pauses at the next new Short after 5 minutes |
| 8 | Use it a second time, then reach the pause again | The button is gone |
| 9 | Reach the limit with comments open, and from a Short opened in search | Shorts still closes |
| 10 | Restart the phone | Count kept, counting still on |
| 11 | Change the time zone or date past midnight | Today starts at 0, yesterday stays in the chart |
| 12 | Turn the service off, open Scrollsitter | "Counting is off" card |
| 13 | TalkBack, largest text, dark mode | Everything readable and reachable |

If detection goes wrong, open **Privacy and permission > Copy test report** (debug builds only).

## Fixing detection

View IDs live in `detect/DetectionRules.kt`. A new app needs one more `ShortsDetector` class, plus its
package name in `res/xml/shorts_watch_service.xml`.

Detection must never read text or content descriptions.
