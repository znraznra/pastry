<div align="center">

<img src="app/src/main/res/drawable/ic_cake_sort_icon.jpg" width="96" height="96" alt="Pastry! App Icon" />

# Pastry!

**An ad-free, zero-permission, offline match-6 patisserie puzzle game for Android.**

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/znraznra/pastry)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://github.com/znraznra/pastry)
[![Privacy](https://img.shields.io/badge/Permissions-Zero%20Declared-0EA5E9?style=flat-square)](#privacy--permissions)
[![Audio Engine](https://img.shields.io/badge/Audio-Procedural%20PCM-E2A03F?style=flat-square)](#features)
[![License: MIT](https://img.shields.io/badge/License-MIT-F59E0B?style=flat-square)](LICENSE)

</div>

---

## Official Download Notice

> **Important:** **GitHub Releases** (`https://github.com/znraznra/pastry/releases`) is the **sole official download source** for **Pastry!**.
> There is **no other official place** (no third-party APK mirrors, app stores, or external sites) authorized to distribute **Pastry!**. Always verify releases come directly from the official GitHub Releases page.

---

## About

**Pastry!** is a cozy, ad-free match-6 cake-sorting puzzle game built in Kotlin and Jetpack Compose for smooth 60 FPS gameplay with minimal battery and memory impact. Designed with warm patisserie tones, a scalloped bakery storefront awning, glossy 3D candy buttons, and tilted 3D-perspective trays, it brings arcade-grade visual polish without accounts, ads, or telemetry.

Engineered around a **pure-Kotlin deterministic puzzle engine** and zero-allocation Canvas drawing, **Pastry!** pairs a 3D perspective `BoardLayout` and sculpted `CakeServingTray` with procedural drooping-icing physics, stage-varying seasonal bakery themes, and hardware-looped procedural music—delivering crisp tactile gameplay completely offline.

---

## Features

- **Orthogonal Match-6 Cascading Engine (`Match6SortEngine`):**
  - Drop or tap-place 3-plate serving batches onto the molded tray grid to automatically fly matching cake slices between adjacent plates.
  - Complete 6-of-a-kind cakes to trigger starburst celebrations, combo multipliers, and bonus coins, backed by a strict consolidation guard (`receiverCount + transferAmount > senderCount`) that prevents infinite slice ping-pong loops.
- **Three Distinct Game Modes:**
  - **Classic Levels:** Progressive stages (`4x3` starter boards expanding to `4x4`) that unlock new desserts, wheel spin tokens, and bakery themes.
  - **Endless Mode:** Relaxed infinite play with milestone scoring and personal best tracking.
  - **Daily Challenge:** Deterministic date-seeded 12-cake board with daily streak tracking and bonus spin tokens.
- **Tilted 3D Trays, Glossy Plates & Drooping Icing Physics:**
  - `BoardLayout` renders a tilted 3D-perspective tray (`rotationX`) with CSS-like layered drop shadows, extruded 3D beveled lips, diagonal specular reflections, and carved circular plate wells.
  - `CakeServingTray` presents upcoming plates on a sculpted pearl-porcelain serving platter matched to the stage theme.
  - Procedural wavy Bézier drooping-icing textures visibly ooze down the 3D cake walls with spring bounce whenever a plate is placed or slices merge.
- **8 Stage-Varying Bakery Trays & Tables (`TableTheme`):**
  - **Auto by Stage** rotates tray, wall wallpaper, wood counter, and serving platter palettes automatically across Classic stages, Daily dates, and Endless milestones (**Lavender & Peach**, **Mint Cafe**, **Blush Gingham**, **Butterscotch Sky**, **Matcha & Bamboo**, **Blueberry Bistro**, **Caramel Macaron**, and **Lemon Veranda**), or lets players pin a favorite theme.
- **Boosters, Recipe Book & Lucky Spin Wheel:**
  - **Boosters:** Coin-earned **Hammer** (clear plate), **Shuffle** (refresh tray), **Move Plate** (relocate), plus premium lifelines **Super Hammer** (3×3 cross smash), **Piping Bag** (instant cake completion), **Oven Blast** (row vaporize), and **Rainbow Glaze** (wildcard merge), supported by a stage **Combo Multiplier system** that multiplies rewards for cascading merges.
  - **Bakery Recipe Book:** 14 unlockable artisanal cake flavors (*Strawberry Shortcake*, *Lemon Tart*, *Matcha Cream*, *Dark Choc Ganache*, *Red Velvet*, *Blueberry Cheesecake*, *Mango Mousse*, *Tiramisu Layer*, and more) with baked counters.
  - **Lucky Spin Wheel:** Daily free spin plus earned spin tokens for coins and boosters.
- **Zero-Permission Procedural Audio & Semantic Haptics (`PatisserieSoundEngine`):**
  - Pre-synthesizes crisp chime, jump, completion, booster, and win-fanfare SFX buffers plus an 8-bar C-major/F/Dm/G music-box waltz played via native `AudioTrack` `MODE_STATIC` loop points (`0%` Kotlin CPU polling, lifecycle-paused in background).
  - Distinct tactile `HapticFeedbackConstants` profiles for pick-up, plate drop, slice merge, and cake completion—all independently toggleable in **Settings**.

---

## How to Use

1. **Choose a Mode:** Launch **Play / Continue Level**, **Endless**, or **Daily** from the decorated patisserie storefront, or browse **Recipes**, **Themes**, and the **Lucky Wheel**.
2. **Drag or Tap to Sort:** Drag any plate from the bottom **CakeServingTray** (or tap a dock plate then tap an empty well) onto the 3D tray grid; matching orthogonal slices automatically jump and merge into 6-slice cakes.
3. **Use Boosters & Customize:** Spend earned coins on **Hammer**, **Shuffle**, or **Move** when the tray fills up, and customize **Sound Effects**, **Background Music**, **Haptic Feedback**, or **Auto by Stage / Trays & Tables** anytime.

---

## Privacy & Permissions

- **Zero Android Permissions Required:** `AndroidManifest.xml` declares **0 `<uses-permission>` entries**—no network, storage, location, camera, microphone, vibration, or notification permissions.
- **100% Offline & Private:** Zero ads, zero analytics, zero telemetry SDKs. Level progress, unlocked recipes, saved boards, and preferences persist strictly on-device in **Room SQLite** and **Jetpack DataStore**.

---

## Low-Impact Architecture

| Component | Implementation | Performance & Battery Strategy |
| :--- | :--- | :--- |
| **3D Board & Cakes** | `BoardLayout` + `CakeCanvasDrawer` | Pre-allocated scratch `Path`/`IntArray` buffers; `drawWithCache` gradients; zero idle transitions |
| **Puzzle Engine** | Pure-Kotlin `Match6SortEngine` | Deterministic wave resolution with monotonic potential guard; zero Android dependencies |
| **Audio & Music** | `PatisserieSoundEngine` (`AudioTrack`) | Static PCM buffers synthesized once; hardware `setLoopPoints` for `0%` background CPU polling |
| **Animations** | Event-driven `Animatable` springs | Triggered solely on placement, slice transfer, burst, or wheel spin; `0%` GPU/CPU when idle |
| **Local Storage** | Room (`BakeryDatabase`) + DataStore | Lightweight local snapshots and preferences with zero network wakeups |
| **CI/CD Releases** | GitHub Actions (`release-apk.yml`) | Automated build, unit test verification, and APK GitHub Release on every push |

---

## Build from Source

### Prerequisites
- JDK 17+ (source/target compatibility Java 11)
- Android SDK (`compileSdk 36`, `minSdk 24`)

### Commands

```bash
# Clone the official repository
git clone https://github.com/znraznra/pastry.git
cd pastry

# Run pure-JVM puzzle engine tests
./gradlew :app:testDebugUnitTest --tests "com.example.Match6SortEngineTest"

# Build debug APK
./gradlew :app:assembleDebug

# Build signed release APK (requires a keystore with alias "upload")
export KEYSTORE_PATH=/path/to/my-upload-key.jks   # defaults to ./my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password
./gradlew :app:assembleRelease
```

On Windows:

```bat
gradlew.bat :app:testDebugUnitTest --tests "com.example.Match6SortEngineTest"
gradlew.bat :app:assembleDebug
```

> Every push automatically runs `.github/workflows/release-apk.yml` to build and publish signed release and debug APKs under **GitHub Releases**. Configure `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` in repository secrets to sign release builds with your production upload keystore.

---

## License

Licensed under the [MIT License](LICENSE) © 2026 **znraznra**.
