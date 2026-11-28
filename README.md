# AMIT DeskHub (Samsung Galaxy Tab S6 Lite)

Apple iPadOS / StandBy-inspired landscape desk dashboard built with **Kotlin + Jetpack Compose** for your Samsung Galaxy Tab S6 Lite.

## Features
- **Auto-Run & Always-On:** Landscape immersive mode, keeps screen awake on your table stand, and auto-launches on tablet boot (`BootReceiver`).
- **Dynamic Theme Schedule:**
  - **Evening Dusk** all day (`6:00 AM – 10:00 PM`)
  - **StandBy Night** automatically at `10:00 PM` (`22:00 – 06:00`) with pure `#000000` background, warm red/amber typography, and automatic screen brightness dimming (`0.08f`).
  - Tap the top-right `Auto • Dusk` / `StandBy Night` pill anytime to preview/toggle manually.
- **Custom Geometric `Λ M I T` Logo:** Rendered as a vector wordmark in the top bar and as the Android adaptive app icon.
- **Fire TV Stick Hub (Option A for Vega OS):** 1-tap launch into the official **Amazon Fire TV** app (for your Vega OS Fire TV Stick) + **Samsung Split-Screen** tip.
- **Full Compact Month Calendar:** Live calendar grid with today highlighted.
- **Gemini & Antigravity Stats:** Shows live stats when your laptop companion is running (`node laptop-companion.mjs`), or `Cached • Laptop Off` when your laptop is off.
- **Quick Apps:** `JioTV+`, `YouTube`, `Prime`, `Hotstar`, `Airtel Xstream`, and `Search`.
- **Samsung Notes:** Persistent quick-note input + 1-tap `Open App` into full Samsung Notes for your S Pen.

## How to Build & Install via USB Debugging
1. **On your Samsung Tab S6 Lite:**
   - Enable **Developer options** (*Settings → About tablet → Software information → tap Build number 7 times*).
   - Turn on **USB debugging** (*Settings → Developer options → USB debugging*).
   - Connect your tablet to your laptop with a USB-C data cable and tap **Allow** on the tablet popup.
2. **Build the APK:**
   - Open `C:\Users\amit4\.gemini\antigravity\scratch\AmitDeskHub` in **Android Studio** and click **Run ▶** (with your Tab S6 Lite selected), **or** build from terminal once JDK 17 + Android SDK are installed:
     ```powershell
     gradle assembleDebug
     adb install -r app\build\outputs\apk\debug\app-debug.apk
     ```

## Optional Laptop Companion (Node.js)
Run on your Windows laptop (already has Node.js installed):
```powershell
node laptop-companion.mjs
```
