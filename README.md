# 🏉 KabaddiArena

A native Android application for tracking, analyzing, and reviewing Kabaddi player performance — built entirely with Jetpack Compose.

---

## 📱 Screenshots

> Coming soon — run the app on a device or emulator to see it in action.

---

## ✨ Features

- **Authentication** — Sign up and log in with email/mobile and password (hashed, stored locally with Room)
- **Match Setup** — Create a new match with player name, opponent team, date, time, location, and optional video/YouTube link
- **Raider Dashboard** — Record raid actions: Touch Point, Bonus Point, Super Raid, Empty Raid, Failed Raid
- **Defender Dashboard** — Record tackle actions: Successful Tackle, Failed Tackle, Super Tackle
- **Court Layout** — Visual court overview for positional awareness
- **Live Action** — Real-time action logging during a match
- **Heatmap Analysis** — Visual heatmap of raid positions on the court (success vs. failed zones)
- **Performance Card** — Stats summary per match: raid success rate, tackle success rate, super raids, bonus points
- **AI Summary** — Gemini 1.5 Flash generates a professional performance summary; falls back to a rule-based summary if the API is unavailable
- **Match History** — Browse and review all past matches; tap any match to re-open its stats
- **Profile** — View account info (name, email, role) and log out
- **Bottom Navigation Bar** — Persistent nav bar with Home, Match, Heatmap, History, and Profile tabs; hidden on auth screens

---

## 🏗️ Architecture

```
KabaddiArena/
├── data/
│   ├── database/       # Room database setup
│   ├── dao/            # Data Access Objects (UserDao, MatchDao, MatchStatsDao)
│   ├── entities/       # Room entities: User, Match, MatchStats, HeatmapPoint
│   └── repository/     # KabaddiRepository — single data source for the ViewModel
├── viewmodel/
│   └── KabaddiViewModel.kt   # All UI state; auth, match, stats, heatmap, AI summary
└── ui/
    ├── auth/           # AuthScreen, LoginScreen, SignUpScreen
    ├── home/           # HomeScreen (quick-action dashboard)
    ├── match/          # MatchStartScreen
    ├── raider/         # RaiderDashboardScreen
    ├── defender/       # DefenderDashboardScreen
    ├── court/          # CourtLayoutScreen
    ├── performance/    # LiveActionScreen, PerformanceCardScreen, HeatmapAnalysisScreen
    ├── history/        # MatchHistoryScreen
    ├── profile/        # ProfileScreen
    ├── navigation/     # Screen, KabaddiNavGraph, KabaddiBottomBar
    └── Theme.kt        # Color palette and MaterialTheme setup
```

**Pattern:** Single-activity, MVVM. `MainActivity` hosts a `Scaffold`; `KabaddiNavGraph` drives all composable destinations; `KabaddiViewModel` (AndroidViewModel) is the single source of truth for all state, exposed as `StateFlow`.

---

## 🛠️ Tech Stack

| Layer | Library / Tool |
|---|---|
| Language | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose 2.8.2 |
| Database | Room 2.6.1 |
| ViewModel | Lifecycle ViewModel Compose 2.8.6 |
| Coroutines | Kotlinx Coroutines 1.9.0 |
| AI Summary | Google Generative AI (Gemini 1.5 Flash) 0.9.0 |
| Build | Gradle 8.5.2, KSP 2.0.21-1.0.27 |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 (Android 15) |

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 35

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/KabaddiArena.git
   cd KabaddiArena
   ```

2. **Add your Gemini API key**

   Open `app/src/main/java/com/kabaddiarena/viewmodel/KabaddiViewModel.kt` and replace the placeholder:
   ```kotlin
   apiKey = "YOUR_GEMINI_API_KEY_HERE"
   ```
   Get a free key at [https://aistudio.google.com/app/apikey](https://aistudio.google.com/app/apikey).

   > **Note:** The app works without a key — it falls back to a rule-based performance summary automatically.

3. **Build and run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or press **Run ▶** in Android Studio.

---

## 📊 Database Schema

### `users`
| Column | Type | Notes |
|---|---|---|
| id | Int (PK) | Auto-generated |
| name | String | |
| email | String | |
| mobile | String | |
| passwordHash | String | `password.hashCode().toString()` |

### `matches`
| Column | Type | Notes |
|---|---|---|
| id | Int (PK) | Auto-generated |
| playerName | String | |
| opponentTeam | String | |
| matchDate | String | |
| matchTime | String | |
| matchLocation | String | Optional |
| videoUri | String | Local video URI |
| youtubeLink | String | YouTube URL |
| createdAt | Long | Epoch ms |

### `match_stats`
| Column | Type | Notes |
|---|---|---|
| id | Int (PK) | Auto-generated |
| matchId | Int | FK → matches.id |
| totalRaids | Int | |
| successfulRaids | Int | |
| failedRaids | Int | |
| emptyRaids | Int | |
| bonusPoints | Int | |
| raidPoints | Int | |
| superRaids | Int | |
| totalTackles | Int | |
| successfulTackles | Int | |
| failedTackles | Int | |
| superTackles | Int | |
| tacklePoints | Int | |
| aiSummary | String | Gemini-generated text |
| heatmapData | String | JSON array of `{x, y, type}` |

---

## 🗺️ Navigation Flow

```
Auth ──► Login ──────────────────────► Home
     └──► SignUp ───────────────────► Home
                                        │
              ┌─────────┬──────────┬───┴────┬──────────┐
           Home       Match    Heatmap   History    Profile
                        │                              │
                   MatchStart                       Logout
                        │
                RaiderDashboard
                        │
               DefenderDashboard
                        │
                  CourtLayout
                        │
                   LiveAction
                        │
                PerformanceCard
                        │
               HeatmapAnalysis
                        │
                  MatchHistory
```

The **bottom navigation bar** (Home / Match / Heatmap / History / Profile) is visible on all screens except Auth, Login, and SignUp.

---

## 🎨 Color Palette

| Name | Hex |
|---|---|
| KabaddiOrange | `#FF6B00` |
| KabaddiDarkOrange | `#E65500` |
| KabaddiGold | `#FFB800` |
| KabaddiDark | `#1A1A2E` |
| KabaddiDarkSurface | `#16213E` |
| KabaddiCard | `#0F3460` |
| KabaddiGreen | `#00C853` |
| KabaddiRed | `#FF1744` |

---

## 🔒 Security Notes

- Passwords are stored as `String.hashCode()` — **not cryptographically secure**. For production, replace with bcrypt or Argon2 (e.g. via the `spring-security-crypto` or `bcrypt` library on Android).
- The Gemini API key is currently hardcoded. For production, move it to `local.properties` and expose it via `BuildConfig`, or use a backend proxy.

---


