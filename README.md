# Magic Calculator (Lite)

A calculator-disguised magic performance app for Android. One magic effect is active at a
time, chosen from a backstage screen opened by holding the `%` key.

This is the trimmed-down build: no accounts, no payments, no cloud, no splash screen, no
launcher disguises, no dialer or gallery identities. The backstage still shows all of those so
the original layout is intact, but only the calculator and the three simple effects work.

---

## Table of contents
1. [Magic effects](#magic-effects)
2. [Trigger gestures](#trigger-gestures)
3. [Secret backstage access](#secret-backstage-access)
4. [First-run tour](#first-run-tour)
5. [Technology stack](#technology-stack)
6. [Project structure](#project-structure)
7. [Build](#build)

---

## Magic effects

Strategies are registered in [MagicRegistry](app/src/main/java/com/magiclite/calculator/core/logic/strategies/MagicRegistry.kt)
and evaluated by [MagicEngine](app/src/main/java/com/magiclite/calculator/core/logic/MagicEngine.kt):

| ID | Effect | How it lands |
| --- | --- | --- |
| `DIGIT_FLIP` | Displayed value is replaced by a custom result | Show the custom trigger value (`66`), then perform any armed gesture to morph it into `99` |
| `LUCKY` | Any calculation collapses to a forced number | Type `777` and press `=`; the spectator then "selects" digits with volume keys, sensor gestures and a shake |
| `PHONE_NUMBER_FORCE` | The result is forced to a preset phone number | Press `=` on any equation, or perform a gesture while a number is on screen |
| `NONE` | — | Panic switch: clears all magic state instantly |

## Trigger gestures

The backstage "Select Trigger Sensor" switches are stored in `SettingsManager.enabledTriggers`
and every one of them is live in [MagicSensors](app/src/main/java/com/magiclite/calculator/core/sensor/MagicSensors.kt):

| Trigger | Gesture |
| --- | --- |
| `PROXIMITY` | Wave a hand over the earpiece |
| `LIGHT` | Cast a shadow over the ambient light sensor |
| `MAGNETIC` | Bring a magnet near the phone |
| `SHAKE` | Shake the device (via [ShakeDetector](app/src/main/java/com/magiclite/calculator/core/sensor/ShakeDetector.kt)) |
| `TILT` | Tilt past ~78° from flat |
| `FACE_DOWN` | Turn the phone face down |
| `GYRO` | Spin the wrist |
| `VOL_UP` / `VOL_DOWN` | Press a volume key — the key is consumed, no volume UI |
| `ROTATE_FLIPS` | Flip the phone face down three times |

`CLAP` and `FINGERPRINT` stay reference-only: they would need microphone and biometric
permissions this build does not request, so their switches snap back.

A 1.2 s cooldown lets only one gesture fire at a time, which matters because tilt, face-down,
flip-count and shake all read the same accelerometer stream.

## Secret backstage access

Press and **hold `%`** on the calculator keypad to open
[SecretActivity](app/src/main/java/com/magiclite/calculator/SecretActivity.kt) — no passcode to
remember, and nothing ever changes on the display. The backstage keeps the original look:
bottom navigation **Magic | Icons | Theme | Calc**, a top bar with edit / settings actions, and
the "Advanced Magic Configurations" and "Select Trigger Sensor" sections.

- **Magic** — switches for Digital Flip, Lucky Number Force and Phone Number Force (one active at a time); selecting one scrolls the screen down to the trigger switches
- **Icons** — the five launcher disguises are shown for reference; tapping one moves the tick but no `activity-alias` is switched
- **Theme** — "App Identity Mode" with Magic Calculator selected; the Dialer and Gallery radios snap back,
  and a "Follow @calculator.magic" row at the bottom asks before opening the Instagram profile
- **Edit Parameters** (pencil) — flip trigger/result, forced lucky number, forced phone number
- **System Settings** (three-dot) — shake sensitivity, sound volume, haptic intensity and a live Sensor Lab

Every advanced-magic card (Dialer Force, Gallery Vault, Online Magic Link, Step-by-Step Reveal,
MoiLock, Explosion, Toxic Time, Ghost Typing, Ghost Recovery, Wallpaper & Voice Force, Submit an
Idea) opens only its **Magician's Performance Guide** — the steps of the trick, nothing else.

There are no toast messages anywhere in this build; a long-press on the clear key performs a
panic reset (`activeMagic = NONE`).

## First-run tour

New users get the five-step `MAGICIAN TOUR` dialog
([InteractiveOnboardingDialog](app/src/main/java/com/magiclite/calculator/core/ui/dialogs/InteractiveOnboardingDialog.kt))
over the calculator: the disguise, the hold-`%` backdoor, the number forces, the sensor
triggers and a final "Your Turn: Hold The % Key". It is not cancelable and has no skip —
`SettingsManager.onboardingSeen` is set when it finishes, so it appears exactly once per install.

## The % spotlight

When the tour ends (or on any later launch) the `%` key is ringed with a pulsing gold halo under
a "HOLD % to open the Backstage" bubble — `viewPercentHalo` + `tvPercentHint` in
[activity_main.xml](app/src/main/res/layout/activity_main.xml), positioned from the key's live
window coordinates by `MainActivity.showPercentHint()`. Both overlays are non-clickable, so the
gesture still lands on the real key. The first successful long-press calls `hidePercentHint()`,
which writes `SettingsManager.percentHintDone` and never shows the lesson again.

## Instagram link

The Theme tab ends with a `cardInstagram` row. Tapping it raises an "Open Instagram?" confirmation;
accepting fires an `ACTION_VIEW` intent for `https://www.instagram.com/calculator.magic/`, which
hands off to the Instagram app or a browser. There is no `INTERNET` permission and no in-app
networking — the link is the only way anything leaves the device, and it only happens after the
performer taps "Open".

## Technology stack

- **Language**: Kotlin, JVM target 17
- **Min SDK**: 23 / **Target & compile SDK**: 35
- **Build**: Gradle 8.7 + Android Gradle Plugin 8.5.2
- **UI**: ViewBinding, Material 3, ConstraintLayout
- **Architecture**: feature modules (`presentation` / `domain` / `data`) with a hand-rolled
  service locator, [AppContainer](app/src/main/java/com/magiclite/calculator/di/AppContainer.kt)
- **State**: `AndroidViewModel` + LiveData, SharedPreferences persistence

## Project structure

```
app/src/main/java/com/magiclite/calculator/
├── MagicApplication.kt            # creates AppContainer
├── MainActivity.kt                # calculator screen + sensor callbacks + hold-% backstage entry
├── SecretActivity.kt              # backstage configuration screen
├── core/
│   ├── audio/SoundManager.kt
│   ├── haptic/HapticManager.kt
│   ├── logic/                     # SettingsManager, MagicEngine
│   │   └── strategies/            # the 3 trick strategies + registry
│   ├── sensor/                    # MagicSensors, ShakeDetector
│   └── ui/
│       ├── calculator/            # CalculatorKeypadController
│       └── dialogs/               # InteractiveOnboardingDialog
├── di/AppContainer.kt             # dependency container + Context extension
└── feature/
    └── calculator/                # MagicViewModel + calculator repository contract/impl
```

Backstage settings are read and written directly through `SettingsManager`
(SharedPreferences) — there is no separate settings/secret layer.

## Build

```bash
# local.properties must point at your Android SDK
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk

gradlew.bat assembleDebug       # debug APK
gradlew.bat testDebugUnitTest   # engine unit tests (app/src/test)
```
