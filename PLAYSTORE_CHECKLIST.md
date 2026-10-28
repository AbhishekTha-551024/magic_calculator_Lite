# Google Play publishing checklist — Magic Calculator (lite)

Everything below was checked against Google's own Play Console / Android developer
documentation on 28 October 2026. Facts about *this* project come from reading
`app/build.gradle`, `gradle/wrapper/gradle-wrapper.properties` and `AndroidManifest.xml`.

---

## 1. Blocking issues — the upload will be refused without these

### 1.1 Target API level: 35 is no longer accepted (must be 36)

Since **31 August 2026**, new apps and updates submitted to Google Play must target
**Android 16 (API 36)** or higher. Today is past that date, so the current
`targetSdk 35` will be rejected on upload.

What has to change in the repo:

| File / key | Now | Needed |
| --- | --- | --- |
| `app/build.gradle` → `compileSdk` | 35 | **36** |
| `app/build.gradle` → `targetSdk` | 35 | **36** |
| `app/build.gradle` → `buildToolsVersion` | "34.0.0" | drop the line, or "36.0.0" |
| `gradle/.../gradle-wrapper.properties` | Gradle 8.7 | **8.11.1+** |
| root `build.gradle` → Android Gradle Plugin | 8.5.2 | **8.9.1+** (AGP 8.9.1 is the minimum that supports compileSdk 36) |
| `minSdk` | 23 | unchanged — Play does not raise the floor |

`android-36` and `build-tools 36.0.0` are already installed in
`C:\Users\abhis\AppData\Local\Android\Sdk\platforms`, so only the Gradle/AGP artifacts need
downloading (one online build; the `--offline` flag has to come off for that first run).

Behaviour to re-test after the bump, because Android 16 changes them for `targetSdk 36`:

- **Predictive back** is on by default for apps targeting 36. Both activities are fine
  (`SecretActivity.onKeyDown` only intercepts the volume keys), but re-check Back from the
  backstage and from the tour dialog. If anything misbehaves, add
  `android:enableOnBackInvokedCallback="false"` to `<application>` as a temporary escape hatch.
- **Edge-to-edge** is enforced; the app already draws edge-to-edge itself
  (`WindowCompat.setDecorFitsSystemWindows(window, false)`), so this should be a no-op.

### 1.2 App Bundle (.aab) + an upload keystore

- New apps must be published as **Android App Bundles**; plain APK uploads are only accepted
  for apps that were already on Play. Build with `gradlew bundleRelease`.
- There is **no keystore in this project and no `signingConfig` for `release`**, so
  `bundleRelease` currently produces an unsigned bundle. Create an upload key once and keep it
  forever:

  ```bash
  keytool -genkeypair -v -keystore magic-calculator-upload.keystore \
          -alias magic-calculator-upload -keyalg RSA -keysize 2048 -validity 10000
  ```

  then reference it from `signingConfigs.release` (keep the keystore and its password **out of
  git**).
- **Play App Signing** is automatic for new apps: Google holds the real signing key (now
  Google-generated, quantum-ready hybrid keys) and your keystore is only an *upload* key. You can
  still substitute your own app signing key, but **only before** the first open-testing or
  production rollout — after that it cannot be reset.

### 1.3 A public privacy policy web page *and* a link to it inside the app — **done**

Google requires both: a privacy-policy URL on the store listing **and** a link visible inside the
app. Both now exist and the live URL resolves:

- **Live URL:** `https://github.com/AbhishekTha-551024/repo/blob/main/privacy.md` — verified HTTP
  200 and renders as a formatted document on 2026-10-28. Use this exact string in Play Console →
  *App contents → Privacy policy* and in the PhonePe form; it is the same constant baked into the
  app (`SecretActivity.PRIVACY_POLICY_URL`).
- The policy states the package `com.magiclite.calculator`, that nothing is collected, that the app
  declares exactly one permission (`VIBRATE`), that sensor readings are processed in memory only,
  and that the Instagram link leaves the app. Contact is `jagatrajjagatraj55102@gmail.com`.
  (`privacy-policy/privacy.html` is the same text as a standalone page, for use only if you ever
  enable GitHub Pages.)
- The in-app link is the **Privacy Policy** row at the bottom of the backstage Theme tab. It asks
  for confirmation first, since leaving the calculator is a visible break of the disguise, then
  hands the URL to the browser.

It must stay publicly reachable worldwide over valid HTTPS with no login wall, and the URL in the
app and in the console must not drift apart.

### 1.4 The 12-tester / 14-day gate (new personal developer accounts)

Accounts created after **13 November 2023** cannot go straight to production. Required sequence:

1. Create the app, fill in content ratings, data safety, declarations.
2. Upload the `.aab` to a **closed test** track.
3. Get **at least 12 testers opted in continuously for 14 days** (their Google accounts must be
   on the closed-test list and they must actually install it from Play — an APK sideload does not
   count).
4. Answer the dashboard questions and **apply for production access**; Google reviews the account,
   not just the build.
5. Open testing only becomes available after production access.

Also expected on a new account: identity verification (government ID + payment profile), a
verified developer email and phone, and **device verification** through the Play Console mobile
app on a non-rooted Android 10+ device. The account fee is the usual **US$25 one-time**.

> Alternative worth knowing: the "limited distribution" hobbyist account tier (launched August
> 2026) caps you at ~20 devices and skips the public store, which is a poor fit if you want
> discoverability.

---

## 2. The one real policy risk for *this* app: hidden functionality

Play's **Deceptive Behavior → Behavior Transparency** rule says an app's functionality must be
"reasonably clear to users", that apps must not include "hidden, dormant, or undocumented
features", and that "techniques to evade app reviews are not allowed". Reviewers must also be able
to reach every feature, and the app must behave identically for a normal user and for a reviewer.

A calculator that secretly opens a magician's control panel is exactly the shape this rule is
written for. It is publishable — magic/mentalism apps with backstage panels are on Play — but only
if you **declare the disguise instead of hiding it**:

1. Say what it is in the listing. Title/short/full description should make clear this is a *magic
   performance* app that looks like a calculator. Do not list it as an ordinary calculator.
2. Include a screenshot of the backstage panel among the store screenshots.
3. Put the unlock gesture verbatim in **App content → App verification → Sign-in details /
   "Any other instructions"**: *"This is a magic performance app. Press and hold the `%` key on the
   calculator keypad for about one second to open the backstage configuration screen."*
4. Never branch on reviewer/geo/device identity — the app has no such logic; keep it that way.
5. Google explicitly rejects "it is only a prank / for entertainment" as an excuse, so the
   disclosure has to be in the listing itself.

Related, smaller risk — **Broken Functionality**. Reviewers tap things. Two surfaces are
deliberately inert in the lite build:

- **Icons tab** — tapping a launcher disguise moves a tick but changes nothing, and unlike the
  Theme tab it carries no "for reference only" caption. Add one, or the reviewer may file it as a
  non-working feature.
- **Advanced magic cards / Dialer & Gallery radios** — these already open a "Magician's
  Performance Guide" and carry the caption *"Dialer and Gallery identities are shown for reference
  only."*, which is the right shape. Keep that wording.

---

## 3. Play Console forms you must complete before the first release

| Form | What to answer for this app |
| --- | --- |
| **App details** | Name (≤30 chars), description (≤4,000), short description (≤80), category (**Tools** or **Entertainment**), contact email, default language |
| **Store settings** | Countries, pricing = free, content rating, ads = **no**, distribution |
| **Content rating (IARC)** | Mandatory questionnaire for every new app; unrated apps are blocked/removed. Expect "Everyone 3+/13+" for a magic app with no user-generated content |
| **Target audience & content** | Choose **13+ and/or 18+ only**. Do **not** tick under-13 or 13–17: that pulls you into the Families policy (self-certified ad SDKs, extra review). Keep artwork and copy free of kid-facing words ("kids", "school", "children") so Google does not reclassify you |
| **Privacy policy** | URL field + the in-app link from §1.3 |
| **Data safety** | Mandatory even with zero collection. This build requests only `VIBRATE`, has **no** `INTERNET` permission, no analytics, no Crashlytics, no ad SDK, no account → declare **"no data collected"**, **"no data shared"**, no encryption/security-practice answers beyond that. Misdeclaration is an enforcement case, so re-check it after every dependency change |
| **Declarations** | Ads: no · Advertising ID: no · Health/Finance/Government/News/Child-safety: not applicable · **US export/encryption declaration**: standard exemption (no custom crypto) · Gambling/crypto/dating: not applicable |
| **App verification / sign-in details** | The hold-`%` instructions from §2 step 3 |
| **Release notes** | "What's new" text for each build |

Permissions declaration review does not apply — `VIBRATE` is a normal permission and the sensors
(proximity, ambient light, accelerometer, gyroscope, magnetometer) need none.

**16 KB page size:** only affects apps shipping native libraries. This app is pure Kotlin/Java
with no `.so` files, so it already complies; the hard cutoff for non-compliant updates is
1 February 2027 and does not apply here.

---

## 4. Graphics and text assets to produce — **done**

| Asset | Spec | File |
| --- | --- | --- |
| Launcher icon | 512×512, 32-bit PNG with alpha, ≤1024 KB | `playstore_assets/icon-512.png` |
| Feature graphic | 1024×500 JPEG or 24-bit PNG, **no alpha** | `playstore_assets/feature-1024x500.png` |
| Phone screenshots | **minimum 2**, maximum 8 per device family; JPEG/PNG; 320–3840 px on the long side; max side ≤ 2× min side; aim ≥1080 px wide | `playstore_assets/screenshots/01…06` (all 1080×1920) |
| Title / short / full description | ≤30 / ≤80 / ≤4,000 characters | `playstore_assets/PHONEPE_UPLOAD.md` |

The six screenshots were captured from the release build on the test phone and framed to an exact
1080×1920 (the phone is 1080×2408, so the UI is scaled to height and centred on the app's own dark
background rather than cropped, which would have cut off the bottom key row). They run calculator
result → Magic List → trigger sensors → Theme/Privacy tab → hold-`%` spotlight → Magician Tour
step 1/5. The last two double as proof that the hidden unlock is documented, which is what Play's
Behavior Transparency rule is looking for.

Do **not** use the stock Android calculator look, and avoid the word "Pro" implying paid features
you do not ship.

---

## 5. Build-side hygiene before the first upload

- `versionCode 1` / `versionName "1.0"` are fine for the first bundle; `versionCode` must strictly
  increase on every upload (max 2,100,000,000) while `versionName` is free-form.
- R8 is already on for release (`minifyEnabled true`, `shrinkResources true`). Before publishing,
  build the release variant once and **click through the whole app on a real device** — R8 can
  strip reflection-style access. ViewBinding/Material need no extra keep rules; add
  `app/proguard-rules.pro` entries only if the release build breaks.
- `allowBackup="false"` is already set — good, it avoids leaking the backstage prefs.
- `android:screenOrientation="portrait"` on both activities means the app is phone/tablet
  portrait-only; Play will not ask for tablet screenshots, but consider whether you want the
  larger-tablet audience.
- Play Vitals needs no SDK and no opt-in; Google collects crash/ANR rates automatically and they
  affect discoverability, so fix the top crashes after launch.
- Test on at least one low-end (Android 6/7) and one current device before the closed test —
  minSdk 23 means real users will arrive on old hardware.

---

## 6. Suggested order of work

1. Bump `compileSdk`/`targetSdk` to 36 + AGP 8.9.x + Gradle 8.11.x, rebuild, re-test on the phone.
2. Generate the upload keystore, wire `signingConfig`, produce `bundleRelease`.
3. Publish a privacy policy page; add the in-app link; add the "for reference only" caption to the
   Icons tab.
4. Create the developer account (or confirm the existing one is verified), pay the fee, finish
   identity + device verification.
5. Fill App details + graphics + IARC + target audience + data safety + declarations + reviewer
   instructions.
6. Upload the bundle to **internal testing** first, smoke-test it, then copy to **closed testing**
   with 12+ opted-in testers and start the 14-day clock.
7. Apply for production access, submit release notes, and roll out.

---

## Sources

- Target API level requirements — https://developer.android.com/google/play/requirements/target-sdk and https://support.google.com/googleplay/android-developer/answer/11926878
- AGP / API level compatibility — https://developer.android.com/build/releases/about-agp
- Android 16 SDK setup — https://developer.android.com/about/versions/16/setup-sdk
- App Bundle requirement — https://support.google.com/googleplay/android-developer/answer/9844279
- Play App Signing — https://support.google.com/googleplay/android-developer/answer/9842756
- 16 KB page size — https://developer.android.com/guide/practices/page-sizes
- Privacy policy requirement — https://support.google.com/googleplay/android-developer/answer/9991801
- Data safety section — https://support.google.com/googleplay/android-developer/answer/10787469
- Content rating / IARC — https://support.google.com/googleplay/android-developer/answer/9859455
- Families policy — https://support.google.com/googleplay/android-developer/answer/9893335
- Deceptive behavior (hidden functionality) — https://support.google.com/googleplay/android-developer/answer/9888077
- Broken functionality — https://support.google.com/googleplay/android-developer/answer/9898783
- Testing requirements for new personal accounts — https://support.google.com/googleplay/android-developer/answer/14151465
- Developer verification — https://developer.android.com/developer-verification
- Store listing assets — https://support.google.com/googleplay/android-developer/answer/1078870
- Code shrink / R8 — https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
