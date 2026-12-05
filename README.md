# PortfolioAnalyzer

**An AI-powered investment portfolio analyzer for Android, built for Indian investors.**

Import holdings from a broker screenshot (Zerodha Kite, Groww, Upstox, INDmoney) with Google
Gemini vision, or add them by hand. Then see your asset allocation, a diversification score based
on the Herfindahl-Hirschman Index, rule-based risk flags, and AI-generated educational insights.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white)
![Hilt](https://img.shields.io/badge/DI-Hilt-2196F3)
![Room](https://img.shields.io/badge/DB-Room-4CAF50)
![Gemini](https://img.shields.io/badge/AI-Gemini%202.5-8E75B2?logo=googlegemini&logoColor=white)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-yellow.svg)

---

## Features

| | |
|---|---|
| 📸 **Screenshot import** | Pick a screenshot with the Photo Picker (no storage permission). Gemini returns structured JSON, and you review and fix each row before anything is saved. |
| 📊 **Dashboard** | Total value, invested amount and P&L in green or red, an animated donut chart of asset allocation, a diversification gauge, risk flags and your top 5 holdings. |
| 🧮 **Diversification score** | Herfindahl-Hirschman Index over holding weights, normalised to 0–100. The same input always gives the same score, and it is unit-tested. |
| 🚩 **Risk flags** | A single holding above 20%, a single sector above 40%, crypto above 10%, fewer than 5 holdings, and no debt allocation. |
| 🤖 **AI insights** | Gemini reviews an **anonymised** summary (percentages and totals only) and returns strengths, concerns, suggestions and a risk level. The result is cached in Room. |
| 📋 **Holdings manager** | Search; sort by value, returns or name; filter by asset type; swipe to delete with Undo; add and edit forms with validation. |
| 🎨 **NeoPOP UI** | A CRED-inspired design system: 3D press buttons, hard shadows, a violet→pink hero gradient, Instrument Serif numbers, a persisted System/Light/Dark switcher with a circular reveal, and charts drawn by hand on a Compose Canvas (no chart library). See [Design](#design). |
| 🧪 **Tested** | Unit tests for the analysis engine, the Gemini parser, validation and two ViewModels, plus a Compose UI test. CI runs on GitHub Actions. |

> **Disclaimer:** educational insights, not financial advice.

---

## Screenshots

Rendered on the JVM with [Paparazzi](https://github.com/cashapp/paparazzi) from the sample portfolio
(`app/src/test/.../ui/ReadmeScreenshots.kt`). To regenerate after a UI change:

```bash
./gradlew recordPaparazziDebug copyReadmeScreenshots
```

| Screen | Dark | Light |
|---|---|---|
| Dashboard | ![Dashboard dark](docs/screenshots/dashboard_dark.png) | ![Dashboard light](docs/screenshots/dashboard_light.png) |
| Holdings | ![Holdings dark](docs/screenshots/holdings_dark.png) | ![Holdings light](docs/screenshots/holdings_light.png) |
| Add holding | ![Add dark](docs/screenshots/add_holding_dark.png) | ![Add light](docs/screenshots/add_holding_light.png) |
| Import review | ![Import dark](docs/screenshots/import_review_dark.png) | ![Import light](docs/screenshots/import_review_light.png) |
| AI insights | ![Insights dark](docs/screenshots/insights_dark.png) | ![Insights light](docs/screenshots/insights_light.png) |

---

## Process

### How the app works

```
 Broker screenshot ──► Gemini vision ──► Review & fix rows ──┐
                                                             ├──► Room ──► Dashboard ──► AI insights
 Manual entry ───────► Validation ───────────────────────────┘
```

1. **Add holdings.** Pick a broker screenshot (Photo Picker, no storage permission) or type a
   holding in. The screenshot is sent to Gemini only when you tap **Analyze**; it returns
   structured JSON, and every extracted row is shown for review with missing values flagged.
   Nothing is saved until you tap **Save**.
2. **Analyse locally.** Allocation, the diversification score (HHI) and the risk flags are
   computed on the device from what is stored in Room. No network call is needed.
3. **Ask for insights.** Only a summary is sent to Gemini: holding count, rounded totals,
   allocation percentages, the top holdings' instrument, weight % and return %, and the risk-flag
   titles. Quantities and buy prices are not sent. The reply is cached, so the Insights tab
   works offline until you regenerate.

### How it was built

| Step | What happened |
|---|---|
| 1. Spec | Feature list, Clean Architecture layers and the security rules (numbers-only prompts, key in `local.properties`, dummy key in CI) were fixed first. |
| 2. Domain and data | Pure-Kotlin use cases (analysis engine, validation, Gemini parsing), Room, Retrofit and Hilt, with unit tests written alongside. |
| 3. Design | The UI was designed in Google Stitch (project *PortfolioAnalyzer NeoPOP*) and read into the code through the Stitch MCP server: tokens, component specs and one mock per screen. |
| 4. Theme and components | The Stitch tokens became `ui/theme` (colours, type, spacing, shapes); then a component library: `NeoPopButton`, `HeroCard`, `BentoCard`, charts, inputs, bottom bar and the theme switcher. |
| 5. Screens | Dashboard, Holdings, Add/Edit, Import and Insights were rebuilt on those components, keeping each ViewModel and test tag unchanged so the logic and tests carried over. |
| 6. Toolchain | Versions were pinned to the Kotlin 2.0 / AGP 8.6 line so the project opens in Android Studio Koala without errors. |
| 7. Verify | `./gradlew assembleDebug testDebugUnitTest assembleDebugAndroidTest`: 69 unit tests pass. The screenshots below are rendered from the same sample portfolio with Paparazzi. |

---

## Design

The UI follows **NeoPOP**, a CRED-inspired system defined in the Stitch project
*PortfolioAnalyzer NeoPOP*: sharp corners, hard offset shadows, 3D buttons with visible edges, and
one loud violet → pink gradient used sparingly. Dark is the default theme; Light and System are one
long-press away.

### Palette

| Token | Dark | Light | Used for |
|---|---|---|---|
| Background | `#0D0B14` | `#F6F1EA` (cream) | Screen, with three slow drifting glows and film grain (API 33+) |
| Hero gradient | `#6D28D9` → magenta → `#FF2E7E` | same | Portfolio value card, insights header, active step |
| Brand pink | `#FF2E7E` | `#FF2E7E` | Primary button face (dark), focus, scan line |
| Brand violet | `#A855F7` | `#A855F7` | Hard shadows, suggestion stripe |
| Pop (lime) | accent tags only | same | "AI" tag, third chart slice — never text on light |
| Gain / Loss / Warning | tonal containers | tonal containers | P&L, risk badge, flags |

Dynamic colour is deliberately off: the brand is the gradient. Every gain/loss value carries a sign
and an arrow too, so colour is never the only signal.

### Typography

- **Instrument Serif** for display numbers and screen titles (44 / 34 sp).
- **Manrope** (variable) for everything else, with tabular figures in amounts so digits don't jump
  while they count up. Labels are uppercase with wide tracking (0.12 em).

### NeoPopButton anatomy

```
 ┌──────────────────────┐╲
 │   GENERATE INSIGHTS  │ │  ← right edge: darker parallelogram
 └──────────────────────┘ │
  ╲______________________╲│  ← bottom edge: darkest parallelogram (5 dp depth)
```

On press the face slides 5 dp down-right into the edges with a spring (damping 0.7) and a haptic
tick. Primary buttons can run a one-off shimmer sweep to draw the eye to the next step. Disabled
buttons dim to 45% and ignore presses.

### Motion

| Where | What |
|---|---|
| Tabs | Fade-through with a 0.96 scale |
| Pushed screens | Shared-axis X; holding avatar and name are shared elements between list and editor |
| Lists and cards | Staggered entrance, 50 ms apart |
| Amounts | Count from the old value to the new one |
| Theme switch | Circular reveal from the toggle (fade below Android 12) |
| Import | Scan line over the screenshot, cycling status text, sweeping gradient bar |
| Insights | Typewriter reveal of the summary, first view only |

All of it respects the system **Remove animations** setting (`ANIMATOR_DURATION_SCALE = 0`): values
snap, reveals are skipped and infinite loops stop.

### Theme switcher

Tap the sun/moon in the dashboard header to flip Light/Dark; long-press for System / Light / Dark.
The choice is stored with DataStore Preferences and read before the first frame, so the splash
screen stays up until the theme is known and the app never flashes the wrong colours.

### Fonts and licences

Both fonts are bundled from [google/fonts](https://github.com/google/fonts) under the SIL Open Font
License 1.1: [Manrope](docs/licenses/OFL-manrope.txt),
[Instrument Serif](docs/licenses/OFL-instrumentserif.txt).

---

## Tech stack

| Area | Library |
|---|---|
| Language | Kotlin 2.2, Coroutines, Flow / StateFlow |
| UI | Jetpack Compose (BOM), Material 3 with a custom NeoPOP theme, DataStore, SplashScreen, Navigation Compose with type-safe `@Serializable` routes |
| Architecture | Clean Architecture + MVVM, unidirectional data flow (`StateFlow<UiState>` + `onEvent(Event)`) |
| DI | Hilt (KSP), `hilt-navigation-compose` |
| Persistence | Room (KSP) with Flow-returning DAOs |
| Networking | Retrofit, OkHttp (logging in debug builds only), kotlinx.serialization |
| AI | Gemini `generateContent` REST API with structured JSON output (`responseSchema`) |
| Images | Coil 3, Photo Picker (`PickVisualMedia`) |
| Testing | JUnit 4, kotlinx-coroutines-test, Turbine, MockK, Compose UI Test |
| Build | AGP 8.6, Gradle 8.13 Kotlin DSL, version catalog, GitHub Actions |

---

## Architecture

```mermaid
flowchart LR
    subgraph UI["UI layer (Compose)"]
        S[Screen composables<br/>stateless + previews]
        VM[ViewModels<br/>StateFlow&lt;UiState&gt;<br/>onEvent&#40;Event&#41;]
    end
    subgraph Domain["Domain layer (pure Kotlin)"]
        UC[Use cases<br/>AnalyzePortfolio · UpsertHolding<br/>ExtractHoldingsFromImage · GenerateAiInsights …]
        RI[[Repository interfaces]]
        M[Models<br/>Holding · PortfolioSummary · RiskFlag · AiInsight]
    end
    subgraph Data["Data layer"]
        PR[PortfolioRepositoryImpl]
        AR[AiRepositoryImpl]
        DB[(Room<br/>holdings · ai_insights)]
        API[[Gemini REST<br/>Retrofit + OkHttp]]
        P[GeminiResponseParser]
    end

    S -- events --> VM
    VM -- state --> S
    VM --> UC
    UC --> RI
    RI -.implemented by.-> PR & AR
    PR --> DB
    AR --> API
    AR --> P
    AR --> DB
```

**Rules**

- `domain` has **no Android imports**. Use cases are plain classes with `operator fun invoke`.
- Each ViewModel exposes a **single `StateFlow<UiState>`** and takes user actions through **one
  `onEvent(Event)`** function (a sealed interface).
- State is hoisted: `XxxScreen` connects the ViewModel through `collectAsStateWithLifecycle()`, and
  `XxxContent` is stateless and previewable.
- Errors are typed (`AppError`), and each one has a friendly message. Nothing crashes on a bad
  network call or malformed JSON.
- Coroutine dispatchers are injected (`@IoDispatcher`, `@DefaultDispatcher`), so tests use
  `TestDispatcher`s.

### Diversification score

```
wᵢ    = valueᵢ / Σ value            (weight of each holding)
HHI   = Σ wᵢ²                       (1/n ≤ HHI ≤ 1)
score = round(100 × (1 − HHI))      clamped to 0..100
```

One holding scores 0. With n equal holdings the score is 100 × (1 − 1/n): 5 → 80, 10 → 90,
20 → 95. See the KDoc in [`AnalyzePortfolioUseCase`](app/src/main/java/com/sahil/portfolioanalyzer/domain/usecase/AnalyzePortfolioUseCase.kt).

---

## Folder structure

```
app/src/main/java/com/sahil/portfolioanalyzer
├── data
│   ├── local        PortfolioDatabase, HoldingEntity, HoldingDao, InsightEntity, InsightDao, Converters
│   ├── remote       GeminiApi, ApiKeyInterceptor, GeminiResponseParser, GeminiPrompts, ImageEncoder, dto/
│   ├── mapper       entity ↔ domain, dto ↔ domain, summary → anonymised payload
│   └── repository   PortfolioRepositoryImpl, AiRepositoryImpl
├── domain
│   ├── model        Holding, AssetType, PortfolioSummary, AllocationSlice, RiskFlag, AiInsight, …
│   ├── repository   PortfolioRepository, AiRepository (interfaces)
│   └── usecase      one class per use case
├── di               AppModule, DatabaseModule, NetworkModule, RepositoryModule, DispatcherModule
├── ui
│   ├── theme        Material 3 theme, dynamic color, finance colors
│   ├── navigation   type-safe routes, NavHost, bottom-nav destinations
│   ├── components   DonutChart, DiversificationGauge, state views, list items
│   └── feature      dashboard · holdings · addholding · importscreenshot · insights
└── util             AppResult, AppError, UiState, CurrencyFormatter (en-IN)
```

---

## Getting started

### Requirements

- Android Studio (latest stable)
- JDK 17
- Android SDK 35

### 1. Get a Gemini API key

1. Open [Google AI Studio → API keys](https://aistudio.google.com/apikey).
2. Click **Create API key** and copy it. A free tier is available.

### 2. Add it to `local.properties`

`local.properties` sits in the project root and is git-ignored. Android Studio creates it with
`sdk.dir`; add these lines:

```properties
GEMINI_API_KEY=your-api-key-here
# Optional (default: gemini-2.5-flash)
GEMINI_MODEL=gemini-2.5-flash
```

The values are compiled into `BuildConfig`. If the key is missing, the app still runs: the AI
features show a clear "add GEMINI_API_KEY" message instead of crashing.

### 3. Build and run

```bash
./gradlew assembleDebug           # build the debug APK
./gradlew installDebug            # install on a connected device or emulator
```

Or open the project in Android Studio and press **Run**.

> **Tip:** in debug builds the empty dashboard has a **Load sample portfolio** button. It seeds 10
> realistic Indian holdings (RELIANCE, HDFCBANK, INFY, TCS, a Nifty 50 index fund, GOLDBEES, a
> liquid fund, a Bharat Bond ETF, BTC and an emergency fund), so you can demo the app without a
> screenshot or an API key.

---

## Testing

```bash
./gradlew testDebugUnitTest            # JVM unit tests
./gradlew connectedDebugAndroidTest    # Compose UI test (needs a device or emulator)
```

| Test | Covers |
|---|---|
| `AnalyzePortfolioUseCaseTest` | totals, P&L, allocation by asset type and sector, HHI score, every risk flag and its threshold |
| `GeminiResponseParserTest` | valid JSON, markdown-fenced JSON, prose around JSON, malformed JSON, empty or missing candidates, safety blocks, truncation |
| `UpsertHoldingUseCaseTest` | required fields, number parsing (₹1,23,456.50), positive and non-negative rules, batch validation |
| `GenerateAiInsightsUseCaseTest` | missing-key and no-holdings guards, the analysed summary passed to the AI (MockK) |
| `DashboardViewModelTest` | loading, empty, content, live updates, sample data, error then retry (Turbine) |
| `ImportViewModelTest` | analyze → review, error and retry, nothing found, missing key, validation highlights, saving only selected rows (Turbine) |
| `HoldingsScreenTest` (UI) | empty state → add a holding → it appears in the list |

---

## API key security

This app calls Gemini **directly from the device** with a key stored in `BuildConfig`. That is
fine for a **personal demo** but **not for production**: anything shipped in an APK can be
extracted.

A production version would:

- send requests through a **backend proxy** (for example Cloud Run or Firebase Functions) that
  holds the key, authenticates users and applies rate limits;
- or use **Firebase AI Logic** with **App Check** to bind requests to a genuine app install.

What the app already does to limit exposure:

- The key travels only in the `x-goog-api-key` header, never in a URL.
- HTTP logging runs only in debug builds, at `BASIC` level, with the key header redacted.
- Insights send only aggregates and percentages: no account numbers, broker names or personal
  identifiers.
- `local.properties` is git-ignored, and CI uses a dummy key.

---

## Future improvements

- **Live prices:** refresh `currentPrice` from a market-data API (NSE/BSE quotes, AMFI NAVs).
- **Firebase sync:** sign in and sync the portfolio across devices.
- **Home-screen widget:** a Glance widget with total value and today's P&L.
- **Multi-module:** split into `:core:domain`, `:core:data`, `:core:ui` and `:feature:*` modules
  with convention plugins.
- XIRR and benchmark comparison against the Nifty 50, SIP tracking, and CSV/CAS statement import.
- Baseline profiles and screenshot tests.

---

## License

[MIT](LICENSE) © 2026 Sahil Bisht
