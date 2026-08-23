# GTA-VI Companion — Complete Setup Guide

---

## ⚡ Quick Compile & Preview (no Firebase needed)

You can build and run the full UI **without a real Firebase project** using the built-in fake-data mode.

### How it works

A `USE_FAKE_DATA` flag is read from `local.properties` and compiled into `BuildConfig`. When `true`:

| Layer | What happens |
|---|---|
| **Repositories** | In-memory fake implementations return hardcoded news, quiz questions, characters, draws, and a demo user with 750 coins |
| **Auth** | A fake UID (`fake-user-001`) is returned instantly — no network sign-in. Google & Phone auth are simulated. |
| **AdMob** | Ad loading is skipped; the "Watch Ad" button simulates an instant +50 coin reward |
| **Play Billing** | Billing connection is skipped; tapping "Unlock Pro" simulates a successful purchase |
| **Cloud Functions** | All server calls are skipped; coin changes are reflected locally |
| **FCM** | No push token registration — the service only activates when a message arrives |

### Turn on (default — already on)

`local.properties` already contains:
```properties
useFakeData=true
```

### Turn off (switch to real Firebase)

```properties
# local.properties
useFakeData=false
```
Then complete **Steps 1–10** below before building again.

### Build & run immediately

```bash
# In the project root (GTA VI/)
./gradlew assembleDebug
./gradlew installDebug
```

> **Important:** Replace `app/google-services.json` with your real Firebase file before setting `useFakeData=false`.  
> The current `google-services.json` is a valid-shaped placeholder — the Gradle plugin accepts it, but real Firebase operations will fail without a live project.

---



---

## Step 1 — Firebase Project

1. Go to [console.firebase.google.com](https://console.firebase.google.com) → **Add project**
2. Name it `gtavi-companion` (or whatever you prefer)
3. Enable **Google Analytics** (recommended for FCM audiences)
4. In the project dashboard → **Project settings** → **Your apps** → **Add app → Android**
   - Package name: `com.gtavi.companion`
   - App nickname: GTA-VI Companion
   - SHA-1: run `./gradlew signingReport` and paste your debug SHA-1
5. Download the generated **`google-services.json`**
6. **Replace** the placeholder file at `app/google-services.json` with the real one

### 1a — Enable Firebase Services

In the Firebase Console, enable each of these:

| Service | Where |
|---|---|
| **Authentication** | Build → Authentication → Sign-in method → Enable **Google**, **Phone**, and **Anonymous** |
| **Firestore** | Build → Firestore → Create database → **Production mode** |
| **Cloud Messaging** | Automatically enabled — note your **Server key** for manual push tests |
| **Remote Config** | Build → Remote Config — add the parameters below |
| **Cloud Functions** | Build → Functions — requires **Blaze (pay-as-you-go)** plan |

### 1b — Google Sign-In Configuration

1. In Firebase Console → **Authentication** → **Sign-in method** → Enable **Google**
2. Add your **Support email** and save
3. Go to **Project settings** → **Your apps** → find the **Web client ID** under the OAuth 2.0 section
4. Update `app/src/main/res/values/strings.xml`:
   ```xml
   <string name="default_web_client_id" translatable="false">YOUR_WEB_CLIENT_ID_HERE</string>
   ```
   > **Note:** If you download a fresh `google-services.json` with the Google sign-in provider enabled, the `google-services` Gradle plugin auto-generates this string. The manual entry serves as a fallback.

### 1c — Phone Auth Configuration

1. In Firebase Console → **Authentication** → **Sign-in method** → Enable **Phone**
2. (Optional) Add test phone numbers: Authentication → **Phone** → **Phone numbers for testing**
3. For **production**, you need:
   - **reCAPTCHA verification** is handled automatically by the Firebase SDK
   - Ensure your Firebase project is on the **Blaze plan** for unlimited SMS verification

### 1d — Remote Config Parameters

Add these in the Remote Config console (Build → Remote Config → Add parameter):

| Parameter key | Default value | Type |
|---|---|---|
| `release_timestamp_millis` | `1763510400000` | Number |
| `daily_reward_items` | `Play today's Quiz,Earn Coins,Join Lucky Draw` | String |
| `coins_per_correct_answer` | `10` | Number |
| `ad_coins_reward` | `50` | Number |
| `max_ads_per_day` | `5` | Number |

Click **Publish** after adding all parameters.

---

## Step 2 — Deploy Firestore Rules & Indexes

```bash
# Install Firebase CLI if you don't have it
npm install -g firebase-tools

# Log in
firebase login

# Set your project
firebase use --add     # select your project from the list

# Deploy rules and indexes
firebase deploy --only firestore
```

---

## Step 3 — Seed Firestore Collections

Manually add documents in the Firebase Console (Build → Firestore → Start collection).

### `quiz_questions` — add at least 10 documents

Each document:
```json
{
  "question": "What is the name of the lead female protagonist in GTA VI?",
  "options": ["Lucia Caminos", "Niko Bellic", "Trevor Philips", "CJ"],
  "correctIndex": 0,
  "category": "characters",
  "difficulty": "easy"
}
```

### `lucky_draws` — add 1–3 active draws

```json
{
  "title": "Grand Prize Draw",
  "prizeName": "$50 Gift Card",
  "iconEmoji": "🎁",
  "entryFeeCoins": 100,
  "winnerAnnounceAt": "<Timestamp: 7 days from now>",
  "totalWinners": 1,
  "rulesText": "Official rules apply. No purchase necessary.",
  "isActive": true,
  "accentColor": "#FF2D6B"
}
```

### `news_posts` — add 3–5 initial articles

```json
{
  "title": "GTA VI Gets an Official Release Date",
  "imageUrl": "https://your-cdn.com/image.jpg",
  "body": "Write your original summary here — do not copy Rockstar's text verbatim.",
  "publishedAt": "<Timestamp: now>",
  "category": "general"
}
```

### `characters` — already seeded in-app

The `CharactersScreen.kt` includes all characters as hardcoded defaults.  
To manage them via Firestore instead, add documents to the `characters` collection
matching the `Character` data model. The app will prefer Firestore data over the
in-app defaults when available.

### `map_locations` — add as Rockstar confirms areas

```json
{
  "name": "Vice City",
  "category": "area",
  "description": "The neon heart of Leonida — sun, sin, and opportunity.",
  "isPremium": false,
  "x": 0.5,
  "y": 0.45,
  "pinColor": "#FF2D6B"
}
```
> `x` and `y` are normalized 0.0–1.0 coordinates on your custom map image.

---

## Step 4 — Deploy Cloud Functions

```bash
cd functions
npm install
npm run build

cd ..
firebase deploy --only functions
```

Expected output: 6 functions deployed:
- `awardQuizCoins`
- `awardAdCoins`
- `claimTelegramReward`
- `enterLuckyDraw`
- `unlockPro`
- `deleteUserData`

### Optional: Enable Telegram Bot Verification

1. Create a Telegram bot via [@BotFather](https://t.me/BotFather) → get the **Bot Token**
2. Add your bot as an **admin** to your channel
3. In `functions/src/index.ts`, uncomment the Bot API block in `claimTelegramReward`
4. Set Firebase Functions config:
   ```bash
   firebase functions:config:set telegram.bot_token="YOUR_BOT_TOKEN" telegram.channel_id="@your_channel"
   firebase deploy --only functions
   ```

---

## Step 5 — AdMob Setup

1. Create an AdMob account at [admob.google.com](https://admob.google.com)
2. Create an **Android app** in AdMob
3. Copy your **App ID** (format: `ca-app-pub-XXXXXXXX~XXXXXXXXXX`)
4. In `app/build.gradle.kts`, replace the placeholder:
   ```kotlin
   manifestPlaceholders["admobAppId"] = "ca-app-pub-YOUR_REAL_ID~XXXXXXXXXX"
   ```
5. Create a **Rewarded** ad unit → copy the **Ad Unit ID**
6. In `app/src/main/java/com/gtavi/companion/ui/earn/EarnCoinsScreen.kt`, replace:
   ```kotlin
   private const val REWARDED_AD_UNIT_ID = "ca-app-pub-YOUR_UNIT_ID/XXXXXXXXXX"
   ```
7. For testing during development, the test IDs already in the code are fine — they'll show real test ads without requiring approval.

---

## Step 6 — Google Play Billing Setup

> **Note:** Billing only works end-to-end when the app is published to Play Console.  
> Use [billing test purchases](https://developer.android.com/google/play/billing/test) during development.

1. Sign into [play.google.com/console](https://play.google.com/console)
2. Create a new app → fill in store listing
3. Go to **Monetize → In-app products → Managed products → Create product**
   - Product ID: `pro_unlock` ← must match `PRO_PRODUCT_ID` in `BillingManager.kt`
   - Name: "GTA-VI Companion Pro"
   - Price: ₹200.00
   - Status: **Active**
4. Add test email accounts: **Monetize → Testing → License testing → Add testers**
5. Upload a signed APK/AAB to **Internal Testing** track before testing purchases

---

## Step 7 — Map Image

The app has a placeholder map view. To show a real game map:

1. Commission or create an **original** fan-art map image (do NOT use Rockstar's official map art)
2. Export at ≥ 2048×2048px as a PNG or WebP
3. Place it at:  
   `app/src/main/res/drawable/map_leonida.png`
4. In `MapScreen.kt`, update the `AsyncImage` `model` parameter:
   ```kotlin
   model = R.drawable.map_leonida,
   ```
5. Update `MapLocation` `x`/`y` coordinates in Firestore to match your image's coordinate space (0.0 = left/top, 1.0 = right/bottom)

---

## Step 8 — Push Notifications Test

1. Firebase Console → **Engage → Messaging → New campaign → Notification**
2. Target: **your app**
3. Send a test message to confirm:
   - System notification appears
   - Notification is saved in the app's notification center
   - Unread badge appears on the bell icon in the top bar

---

## Step 9 — Privacy Policy & Terms of Service (Required for Play Store)

Play Store **requires** a Privacy Policy URL for any app collecting personal data.

1. Create a Privacy Policy covering:
   - What data you collect (display name, email, phone number, coin balance, usage data)
   - How Firebase/AdMob processes data
   - User rights (account deletion — already implemented in-app)
   - Contact information
2. Host it at a public URL (e.g., `https://your-site.com/privacy`)
3. Update the URL in `ProfileScreen.kt`:
   ```kotlin
   Uri.parse("https://your-site.com/privacy")
   ```
4. Submit the URL in Play Console → **Policy → App content → Privacy Policy**

Free tools: [privacypolicygenerator.info](https://privacypolicygenerator.info) or [termsfeed.com](https://termsfeed.com)

---

## Step 10 — Build & Run

```bash
# Sync Gradle and build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Run unit tests
./gradlew :app:testDebugUnitTest

# Run connected UI tests (requires emulator or device)
./gradlew :app:connectedDebugAndroidTest
```

> **Min requirements:** Android Studio Hedgehog or newer, Android Gradle Plugin 8.5+, JDK 17+

---

## Architecture Quick Reference

```
GTA-VI Companion/
├── app/src/main/java/com/gtavi/companion/
│   ├── GTAVIApp.kt               — Application class (Hilt + Firebase init)
│   ├── MainActivity.kt            — Single Activity, Auth gate + Scaffold host
│   ├── MainViewModel.kt           — Top bar state (username, coins, notifs)
│   ├── core/
│   │   ├── auth/AuthHelper.kt    — Auth abstraction (Google, Phone, Anonymous)
│   │   ├── data/model/Models.kt  — All Firestore data classes
│   │   ├── data/repository/      — Interfaces + Firestore implementations
│   │   ├── data/local/           — DataStore (daily flags, cache)
│   │   └── di/AppModule.kt       — Hilt modules
│   ├── ui/
│   │   ├── auth/                  — AuthScreen, AuthViewModel (Google + Phone)
│   │   ├── theme/                 — Color, Type, Theme, Gradients
│   │   ├── components/            — Shared composables
│   │   ├── navigation/            — Screen routes, NavGraph, TopBar, BottomNav
│   │   ├── home/                  — HomeScreen + HomeViewModel
│   │   ├── map/                   — MapScreen + MapViewModel
│   │   ├── earn/                  — EarnCoinsScreen, QuizScreen + ViewModels
│   │   ├── draw/                  — LuckyDrawScreen + ViewModel
│   │   ├── characters/            — CharactersScreen + ViewModel
│   │   ├── pro/                   — ProGateScreen, ProPaywallScreen + ViewModel
│   │   ├── notifications/         — NotificationsScreen + ViewModel
│   │   ├── profile/               — ProfileScreen + ViewModel
│   │   └── news/                  — NewsDetailScreen + ViewModel
│   └── service/
│       ├── FcmService.kt          — Firebase Cloud Messaging receiver
│       └── BillingManager.kt      — Google Play Billing wrapper
├── functions/src/index.ts         — All Cloud Functions (coin logic, pro unlock)
├── firestore.rules                — Security rules (no direct client writes)
├── firestore.indexes.json         — Composite indexes
└── firebase.json                  — Firebase CLI deployment config
```

---

## Authentication Flow

The app uses a multi-method authentication system:

1. **Google Sign-In** — One-tap Google authentication using Firebase Auth + Google Play Services
2. **Phone Number OTP** — SMS-based verification with 6-digit codes
3. **Guest Mode** — Anonymous Firebase Auth (users can upgrade later)

### How it works

- On first launch, the `AuthScreen` is shown with options for Google, Phone, or Guest
- If the user is already authenticated (non-anonymous), the auth screen is skipped
- Anonymous users who later sign in with Google/Phone have their accounts **linked** — all coins and progress are preserved
- Sign-out from the Profile screen returns the user to anonymous state

### Key files

| File | Purpose |
|---|---|
| `core/auth/AuthHelper.kt` | Interface + Real/Fake implementations |
| `ui/auth/AuthScreen.kt` | Premium sign-in UI (Google + Phone OTP) |
| `ui/auth/AuthViewModel.kt` | Auth state management |
| `MainActivity.kt` | Auth gate — shows AuthScreen before main app |

---

## Legal Checklist Before Launch

- [ ] App name and branding use **no Rockstar/GTA trademarks** in the app title
- [ ] Footer attribution on Pro paywall and profile: *"Grand Theft Auto VI is a trademark of Take-Two Interactive Software, Inc."*
- [ ] All character bios, news articles, and location descriptions are **original writing** — not copied from Rockstar's website or press coverage
- [ ] Map image is **original fan art** — not Rockstar's official map or promotional art
- [ ] Lucky Draw has **"no purchase necessary"** language visible to users
- [ ] Privacy Policy URL is live and linked in both the app and Play Console
- [ ] Account deletion path is functional (required by Play Store for apps with user accounts)
- [ ] AdMob compliant with [Google's ad policies](https://support.google.com/admob/answer/6128543)
- [ ] Play Store target SDK is the latest required version (check Play Console → Policy → Target API level)
