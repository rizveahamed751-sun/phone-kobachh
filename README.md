# ফোন কবচ · Phone Kobach

**ফোন হারালে বা ছিনতাই হলে কী করবেন — একটা একটা করে, বাংলায়।**
A Bangla-first web app that helps you prepare before a phone is lost, then walks you through the critical first hour after, in the order that protects your money first.

Built for Arohon's *Build for Bangladesh* challenge (Dec 2026).

## The problem

- More than 10,000 phones are lost, stolen or snatched in Bangladesh every month (police sources cited by Prothom Alo).
- Money goes fast: in one reported case, snatchers used the victim's phone apps to withdraw Tk 60,000 the same night, even after he had blocked his SIMs.
- Police need the **IMEI** to trace a phone, but most people only find out what it is after the phone is gone.
- Online GD needs a working mobile number and a live photo, which is hard right after losing your phone.

Everything you need after losing a phone was on the phone. Phone Kobach fixes that.

## How it works

**Get ready (4 short screens, about 2 minutes):** phone type and IMEI (dial `*#06#`), phone name; mobile number and operator, which of bKash / Nagad / Rocket you use, one bank with the helpline from the back of the card; your name, Gmail/Apple ID and one family number; then a 6-digit PIN. The last screen asks you to send a locked copy to family or your own email, and to turn on Find Hub / Find My.

Everything is encrypted on the device with the PIN (AES-GCM, key from PBKDF2-SHA-256, 250,000 iterations). The locked copy can be opened on any phone with the PIN, so your details survive even if the phone is gone. PINs, passwords and card numbers are never collected.

**Emergency:** tap *lost* or *snatched*, enter your PIN (or start without it), and follow 7 steps:

| # | Step | When |
| --- | --- | --- |
| 1 | Lock money accounts (bKash 16247, Nagad 16167, Rocket 16216, your bank) | Now, within 5 min |
| 2 | Lock the phone (Mark as lost — not Erase) | Now, within 15 min |
| 3 | Block the SIM (121 from the same company) | Now, within 15 min |
| 4 | Change passwords: Gmail/Apple ID, Facebook, WhatsApp email | Within 1 hour |
| 5 | Tell everyone (ready-made WhatsApp message) | Within 1 hour |
| 6 | File a GD (text written for you, with IMEI) | Today |
| 7 | Get a new SIM at the company's own centre | Within 1–3 days |

Each step is one screen: a short instruction in plain Bangla, big call/link buttons, a "keep ready" list filled in from your saved details, and a folded "why does this matter?" with the official source. Pills at the top show which steps are done.

## Design principles

- Bangla by default, English toggle. Short sentences, 18px+ text, large tap targets.
- One task per screen, same layout every time. No accounts, no server, no animations.
- Works on cheap Android phones and slow internet. Single HTML file, no build step.

## Privacy

- No server, no database, no analytics.
- Saved details are encrypted with the user's PIN before being stored in the browser. The PIN is never stored.
- The backup code is the same encrypted data; it is useless without the PIN.
- Emergency progress (which tasks are done, GD fields) is stored unencrypted in the browser so a refresh doesn't lose it; it contains no PINs or passwords.

## Sources (checked 1 Dec 2026)

| Fact | Source | Type |
| --- | --- | --- |
| bKash helpline 16247; inform immediately if phone lost | bkash.com/en/page/security-tips | Official |
| bKash: money from an inaccessible account (photo, ID, phone with active SIM) | bkash.com customer service page | Official |
| Rocket / Dutch-Bangla Bank 24-hour call centre 16216 | dutchbanglabank.com/help-desk/faq.html | Official (bank FAQ) |
| Nagad helpline 16167 / 09609616167 | TBS, Jago News (BSS); EBL campaign FAQ | **News only — not shown on nagad.com.bd when checked** |
| Operator customer care 121; BTRC helpdesk 100 | bd.airtel.com NEIR page (Robi/Airtel) | Official |
| Replacement SIM only at operator's own sales centre | BTRC, reported by Daily Star | News |
| Replacement SIM needs NID and fingerprint | skitto.com lost-SIM FAQ (Grameenphone brand) | Official |
| GD copy recommended for lost SIM | Robi/Airtel subscription terms | Official |
| Find / lock / erase Android; IMEI visible in Find Hub | support.google.com/android/answer/6160491 | Official |
| Turn on Find Hub in advance | support.google.com/android/answer/3265955 | Official |
| Sign out of a lost device | support.google.com/accounts/answer/3067630 | Official |
| iPhone: Mark as Lost at iCloud.com/find, no verification code needed | support.apple.com/120837 | Official |
| WhatsApp: email support@whatsapp.com "Lost/Stolen: Please deactivate my account" + number | WhatsApp Help Center via UAE TDRA (Gulf News) | Secondary — the official FAQ page could not be fetched |
| Online GD needs NID, active mobile number, live photo | Jago News | News |
| Mention IMEI in the GD | 12 APBn via Dhaka Tribune | News |
| NEIR lost-handset option not yet available | bd.airtel.com NEIR FAQ | Official |

All sources live in the `SRC` object at the top of the script in `index.html`, and every task screen links to its own sources. Re-check them before each release.

### Still to confirm

- Nagad's helpline on an official Nagad page.
- Whether Rocket accounts are locked through the same 16216 call centre (the official FAQ confirms 16216 for DBBL cards).
- Each operator's number for calling from a *different* operator (only 121 from the same operator is confirmed).

## Project files

| File | Purpose |
| --- | --- |
| `index.html` | The whole app (HTML, CSS and JavaScript in one file) |
| `fonts/` | Hind Siliguri and Poppins, bundled so the app works offline |
| `icons/`, `favicon.svg` | App and browser icons |
| `manifest.webmanifest`, `sw.js` | Lets people install the website from Chrome and use it with no internet |
| `android/` | Android app (APK) project — a small WebView shell around `index.html` |
| `.github/workflows/android-apk.yml` | Builds the APK on GitHub automatically |
| `vercel.json` | Vercel config: clean URLs, fallback to `index.html`, security and cache headers |
| `package.json` | Local preview and deploy scripts (no dependencies, no build step) |
| `.gitignore` | Keeps build output and the signing key out of git |

## Android app (APK)

The Android app shows the same `index.html`, bundled inside the APK, so it works fully offline.
It needs **no permissions**. "Call" buttons open the phone dialler, links open the browser or
WhatsApp, "Send with another app" opens the Android share sheet, and the phone's back key goes one
screen back.

### Build it on GitHub (no Android Studio needed)

1. Push this project to GitHub (branch `main`).
2. Optional but recommended — add a release key so every new APK installs over the old one:
   repo **Settings → Secrets and variables → Actions → New repository secret**, add
   `PK_KEYSTORE_BASE64`, `PK_KEYSTORE_PASSWORD`, `PK_KEY_ALIAS`, `PK_KEY_PASSWORD`
   (values are in the private `signing/` folder — never commit it).
3. Open the **Actions** tab → **Build Android APK**. It runs on every push; you can also press
   **Run workflow**. After about 5 minutes open the finished run and download
   **phone-kobach-apk** (a zip with `phone-kobach.apk` inside).

Without the secrets the APK is signed with a temporary debug key: it installs fine, but a later
build may need the old app uninstalled first.

### Build it on your computer

Open the `android` folder in Android Studio → **Build → Build APK(s)**. The web files are copied
into the app automatically at build time.

### Install on a phone

Send the APK to the phone, open it, and allow "Install unknown apps" for the app you opened it
with (Files, Chrome or WhatsApp). Android will warn that the app is from an unknown developer —
that is normal for apps installed outside the Play Store.

## Install from Chrome (no APK)

Open the Vercel site in Chrome on Android → menu ⋮ → **Add to Home screen / Install app**.
It gets its own icon and works without internet after the first visit.

## Run locally

Needs Node.js 18 or newer.

```bash
npm run dev        # opens a local server at http://localhost:3000
```

Or just open `index.html` in a browser.

## Deploy on Vercel

**Option A — from GitHub (recommended):**

1. Push this folder to a public GitHub repo.
2. In Vercel, click **Add New → Project** and import the repo.
3. Settings: Framework Preset **Other**, Build Command **empty** (or `npm run build`), Output Directory **empty** (root `.`), Install Command **empty**.
4. Click **Deploy**. Every push to the main branch redeploys automatically.

**Option B — from your computer:**

```bash
npm run deploy     # runs: npx vercel --prod (asks you to log in the first time)
```

### What `vercel.json` sets

- **Clean URLs** and a fallback so any unknown path shows the app instead of a 404.
- **Content-Security-Policy** that only allows the app's own code and Google Fonts. The app makes no network requests, so nothing else is allowed.
- `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: no-referrer`, HSTS, and a `Permissions-Policy` that blocks camera, microphone and location.
- `index.html` is always revalidated, so users get the latest version right after a deploy.

## Not legal advice

Phone Kobach is a guide. It is not an official government, police, bank or operator service. Always follow instructions from your bank, operator and police station.
