# PhonePe Appstore / Indus Appstore — upload sheet

Paste the blocks below straight into the console. Fields are in the order the console asks.

---

## Step 1 — App name

```
Magic Calculator
```

Package: `com.magiclite.calculator` · Version `1.0.0` (code 1) · Upload `app/build/outputs/apk/release/app-release.apk`

---

## Step 2 — App Listing Description

### Short Description (max 200 characters)

```
Turn your phone into a magic trick. A real calculator that hides 3 mind-reading effects and 12 secret sensor triggers. Works offline — no account, no ads, no data.
```

### Description (max 4000 characters)

```
Magic Calculator looks and works like a clean, fast calculator — and hides a magician's backstage behind a secret gesture.

Do a normal sum for anyone watching, then hold the % key for a moment. The calculator opens into the Magic List: three real performance effects, plus twelve sensor triggers so the reveal happens on your command.

THE THREE EFFECTS

• Digital Flip — you type a number and the display silently changes to the one you prepared. Set your target digits in Edit Parameters first.
• Lucky Number Force — a playful force for "guess my number" routines.
• Phone Number Force — the spectator types any 10-digit number in front of you. Press "=" and the display lands on the number you saved earlier.

TWELVE TRIGGER SENSORS

Fire the effect without touching the screen: proximity wave, light (shadow) trigger, magnetic ring, accelerometer shake, accelerometer tilt, face-down flip, gyroscope spin, volume up key, volume down key, 3 rotations (180°), microphone clap and fingerprint. Arm or disarm each one individually.

BUILT LIKE A REAL CALCULATOR

Standard arithmetic with division, multiplication, subtraction and addition, percentages, backspace, AC, plus/minus and decimals. Large high-contrast keys that work one-handed, and it opens instantly — no splash screen, no sign-in.

PRIVATE BY DESIGN

• No internet permission at all, so nothing can leave the device
• No accounts, no analytics, no adverts, no trackers
• Every setting and forced number is stored only in the app's own storage on your phone
• The only permission is vibration, used for haptic feedback

The Theme tab links to the developer's Instagram (@calculator.magic) and to the full privacy policy. Both open only after you confirm.

Built for close-up magicians, hobbyists and anyone who enjoys a clever secret inside an ordinary app.

MAGIC IS A PERFORMANCE: please use it to entertain people, never to deceive anyone out of money, data or consent.
```

### Screenshots (upload in this order, 1080 × 1920, 2–8 allowed)

1. `playstore_assets/screenshots/01_calculator.png`
2. `playstore_assets/screenshots/02_magic_list.png`
3. `playstore_assets/screenshots/03_trigger_sensors.png`
4. `playstore_assets/screenshots/04_theme_privacy.png`
5. `playstore_assets/screenshots/05_hold_percent.png`
6. `playstore_assets/screenshots/06_magician_tour.png`

### Mandatory icon

`playstore_assets/icon-512.png` — 512 × 512 PNG.

---

## Step 3 — Support & Website

| Field | Value |
|---|---|
| Support email | `jagatrajjagatraj55102@gmail.com` |
| Privacy policy URL | `https://github.com/AbhishekTha-551024/repo/blob/main/privacy.md` |
| Website (optional) | `https://www.instagram.com/calculator.magic/` |

The policy URL resolves publicly today (GitHub renders the Markdown as a formatted page) and is the
same string baked into the app, so the listing text, the console field and the in-app link all
match.

---

## Step 4 — Category / rating / declarations

| Console question | Answer |
|---|---|
| Category | Tools (or Entertainment — either is accurate) |
| Content rating | Everyone / 3+ |
| Ads | No |
| In-app purchases | No |
| Login required | No |
| Data collection | None. The app has no INTERNET permission and stores only local settings |
| Permissions declared | `android.permission.VIBRATE` only |
| Target audience | 13+ (general audience). Do **not** tick "designed for children" |
| Government / political / gambling content | None |

If the console asks for a permissions declaration, list **VIBRATE — haptic feedback during a
trick** and nothing else.

---

## Reviewer notes (paste if the console has a free-text box)

```
The app is a calculator. Holding the % key for one second opens the magician's backstage
("Magic List"), where three magic effects can be armed. This is a disclosed feature, described in
the store description. The backstage also lists Advanced Magic items and Dialer/Gallery identity
options; these are visible for reference only and are intentionally inert in this build. No data
is collected: the app declares no INTERNET permission and only VIBRATE.
```
