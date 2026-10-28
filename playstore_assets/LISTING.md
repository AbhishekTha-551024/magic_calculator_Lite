# Store listing copy — Magic Calculator (v1.0.0)

Ready-to-paste text for **Google Play**, **PhonePe Appstore** and any other Android store.
Character limits are Play's; PhonePe accepts the same fields.

---

## 1. Play Console → Store presence → Main store listing

**App name (≤ 30 chars)**

```
Magic Calculator: Mentalism
```
(27 characters)

Alternates if the name is disputed — see §6:
```
Magic Calculator Trick
CalcMancer — Magic Calculator
Calculator Magic Backstage
```

**Default language:** English (United States) · **Category:** Tools · **Tags:** none required

**Developer contact email** (Play Console → App details): `jagatrajjagatraj55102@gmail.com`

**Short description (≤ 80 chars)**

```
Real calculator with hidden magic tricks: forces, flips and sensor reveals.
```
(75 characters)

**Full description**

```
Magic Calculator is a performance tool for magicians, mentalists and street performers. To the
audience it is a completely ordinary calculator that really does the maths — 25 + 25 is still 50,
and you can hand the phone over for inspection. For the performer it hides a backstage panel that
controls the trick.

HOW THE BACKSTAGE OPENS
Press and hold the % key on the calculator for about one second. The backstage screen opens with no
visible change on the display, so nothing gives the secret away while a spectator is watching.
A first-run tour teaches the gesture, and the % key is highlighted until you have used it once.
A long press on the clear key instantly disarms every trick.

THREE BUILT-IN EFFECTS (one active at a time)
• Digital Flip — the audience sees one number, the display turns it into another. Show your trigger
  value, then pass your hand over the top of the phone and the result changes in front of them.
• Lucky Number Force — any calculation collapses to the number you predicted. Type 777 and press =,
  then let the spectator "choose" digits with the volume keys, sensor gestures or a shake.
• Phone Number Force — the spectator types any ten digits; the calculator reveals your phone number.

HANDS-FREE TRIGGERS
Each effect is revealed by a gesture you choose in the backstage, so both your hands stay visible:
proximity wave, light shadow, magnet, shake, tilt, turning the phone face down, a gyro spin, three
flip-overs, or either volume key. A 1.2 second cooldown means only one gesture can fire at a time.
Clap and fingerprint switches are shown as reference only — this build requests no microphone and no
biometric permission.

TUNE THE PERFORMANCE
Edit Parameters holds the flip trigger and result, the forced lucky number and the forced phone
number. System Settings holds shake sensitivity, sound volume and haptic intensity, plus a live
Sensor Lab that shows every sensor reading so you can dial the gestures in before you go on stage.

PRIVACY AND PERMISSIONS
This app has no internet permission, no ads, no analytics and no account. It requests one
permission: vibrate. Sensor readings are used live on the device to detect your gesture and are
never stored or sent anywhere. All settings stay in the app's own storage on your phone and are
removed with it. Privacy policy: https://github.com/AbhishekTha-551024/repo/blob/main/privacy.md

Icon disguises and the Dialer / Gallery identity options are shown for reference only in this
version — the app always launches as Magic Calculator, and those switches change nothing.

Built by a performer who got tired of carrying a gimmick phone. Practice the routine, not the button.
```

---

## 2. Play Console → App content (mandatory answers)

**App verification / "Any other instructions" for reviewers — paste this verbatim:**

```
This is a magic performance app that deliberately looks like an ordinary calculator. To open the
hidden configuration panel: press and HOLD the "%" key on the keypad for about one second (a short
tap does nothing). The first-run tour teaches the same gesture and then highlights the % key.
Inside you get: Magic tab = three effect switches (Digital Flip, Lucky Number Force, Phone Number
Force) plus a trigger-gesture list; Icons tab = reference-only launcher disguises; Theme tab =
identity radios (Dialer/Gallery are reference only), an Instagram link and the Privacy Policy link;
pencil icon = Edit Parameters; three-dot menu = System Settings with a live Sensor Lab.
A long press on the clear (C) key resets all magic to off.
The app has no login, no account and no internet permission, so there is nothing to sign in to.
Package name: com.magiclite.calculator
```

**Privacy policy URL:** `https://github.com/AbhishekTha-551024/repo/blob/main/privacy.md`
Must match `PRIVACY_POLICY_URL` in `SecretActivity.kt`, and GitHub Pages must be switched on for the
`repo` repository (Settings → Pages → Deploy from a branch → `main` / root) — the file currently
exists only as raw markdown, which is not an acceptable policy page.

**Data safety form — the answers that match this build:**

| Question | Answer |
| --- | --- |
| Does your app collect or share personal data? | **No** — "I, as the developer, will not collect or share personal or sensitive data from this app" |
| Encryption in transit | Not applicable (no data leaves the device; the app has no INTERNET permission) |
| Deletion requests | Not applicable — nothing to delete |
| Security review / independent verification | Not applicable |

Before every future release, re-run this check: `grep -r "uses-permission\|http\|Firebase\|AdView" app/src/main`
and confirm the answer is still "no data collected".

**Content rating (IARC questionnaire):** answer honestly — no violence, no sexual content, no
gambling, no user-generated content, no profanity. Expected result: **Everyone / 3+**.

**Target audience & content:** tick **13+** and/or **18+ only**. Do not tick any age group below 18
unless you are prepared to comply with the Families policy.

**Declarations:** Ads — **No** (so no "Contains ads" label) · Applies to children — **No** ·
Health / Finance / Government / News — **Not applicable** · Dating / Gambling / Crypto — **No** ·
US export compliance — **Not applicable / ECCN EAR99** (no encryption).

**Access permission for testing:** not needed (no sign-in).

---

## 3. Release / version info

**Release name:** `1.0.0 (1)`
**Release notes ("What's new"), ≤ 500 chars:**

```
First public release.

• A real calculator with three built-in mentalism effects: Digital Flip, Lucky Number Force and Phone Number Force
• Hands-free reveals: proximity, light shadow, magnet, shake, tilt, face-down, gyro spin, triple flip, volume keys
• Hidden backstage — press and hold % to arm an effect, edit the forced numbers and tune the sensors
• Sound, haptic and shake-intensity sliders, live Sensor Lab, first-run tour
• No account, no ads, no analytics, no internet permission
```

---

## 4. PhonePe Appstore (developer.phonepeappstore.com)

PhonePe's store accepts **APK or AAB**, is free to list and takes **zero commission**. You sign the
APK yourself — the Google Play upload key works, no Play involvement is required.

Upload: `app/build/outputs/apk/release/app-release.apk` (self-signed, release, R8-shrunk).

Fields mirror Play: name, short/long description, category (Tools), icon 512×512, screenshots,
privacy policy URL, contact email. Their flow is "register → identity verification → upload →
automated checks → human review".

### 4.1 The "Category / Age Group / Category Declaration" step

| Field | Choose | Why |
| --- | --- | --- |
| Application Type | **Apps** (not Games) | Picking Games swaps the category picker for game genres (Casino, Trivia, …) and invites extra scrutiny. This is a calculator. |
| Category | **Tools** | Matches what the app actually is. `Utilities` is not a top-level Indus category. |
| Sub-category | the calculator / everyday-tools entry under Tools | Exact sub-category labels are not published; avoid anything labelled **Utility** — in their documentation that row means BBPS bill-payment apps and triggers a BBPS agreement upload. |
| Age Group | **3+ / Everyone** | Manual choice, no questionnaire. No user content, no ads, no purchases, nothing age-restricted. |
| Category Declaration | **leave empty / No** | Marked optional. It exists so regulated categories (RMG gaming, lending, insurance, pharmacy, wallet, trading, NGO) can attach licences. A calculator attaches nothing. |

Their Developer Policy lists "incorrect or misleading metadata — update descriptions, screenshots,
**categories**, or declarations to match the app" as a rejection cause, so keep Tools here even if
Entertainment looks like a better fit for a magic app.

Two hard gates on this store: the **privacy policy URL is mandatory** (so the `privacy.md` rename
has to be done before submitting) and the build must target **SDK 30+** — this app is on 36.


Two things to confirm on signup, because Google's docs do not cover them: whether PAN/GST is needed
for an individual developer, and whether they require an Indian phone number for the account.

**Why this matters for 2027:** Google's *Android developer verification* currently applies to
Brazil, Indonesia, Singapore and Thailand (from 30 Sep 2026) and is announced as global for all apps
on certified Android devices in 2027. A PhonePe-only distribution plan will very likely need Google
verification later, so publishing on Play now — while you are building the 12-tester closed test —
is the safer long game.

---

## 5. Other Indian distribution channels (same APK/AAB, no Google Play needed)

| Store | Developer portal | Artifact | Fee |
| --- | --- | --- | --- |
| PhonePe Appstore | developer.phonepeappstore.com | APK / AAB / APKS | Free, 0% commission |
| Samsung Galaxy Store | seller.samsungapps.com | APK / AAB | Free |
| Xiaomi GetApps | global.developer.mi.com | APK | Free |
| Amazon Appstore | developer.amazon.com | APK / AAB | Free |
| OPPO App Market | developers.oppomobile.com | APK | Free |
| Aptoide | connect.aptoide.com | APK | Free |

---

## 6. Name risk

"Magic Calculator" is used by several existing Play listings, and "Magic Calculator V3" is the brand
of a physical cheat gadget. Expect a naming objection rather than a takedown. Before you commit:
search the name in the Indian TM Registry (ipindia.gov.in) and in Play, and keep one alternate from
§1 ready. The `applicationId` (`com.magiclite.calculator`) does not have to match the display name, so
renaming later only costs a listing edit.
