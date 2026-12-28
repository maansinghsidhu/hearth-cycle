# HearthCycle — Design Identity (`com.northfield.hearthcycle`)

## 1. Brand Archetype & Mood
- **Archetype:** *Craftsman Homeowner Almanac* — inspired by heritage hardware manuals, brass workshop gauges, and warm terracotta field almanacs.
- **Emotional Tone:** Grounded, capable, calm preparedness. No sterile clinical blues, no generic purple gradients, and no clutter. Every home system reads like a well-kept craftsman's service card.

## 2. Color System (WCAG AA >= 4.5:1 Verified)
- **Light Surface Hierarchy:**
  - `background` / `surface`: `#FAF7F2` (Warm Almanac Paper)
  - `surfaceContainerLowest`: `#FFFFFF`
  - `surfaceContainerLow`: `#F4EFE6`
  - `surfaceContainer`: `#EDE6DA`
  - `surfaceContainerHigh`: `#E4DBCD`
  - `onSurface`: `#1E1B18` (15.4:1 on `#FAF7F2`)
  - `onSurfaceVariant`: `#544D46` (7.7:1 on `#FAF7F2`)
- **Dark Surface Hierarchy:**
  - `background` / `surface`: `#171412` (Charred Cedar)
  - `surfaceContainerLow`: `#1F1B18`
  - `surfaceContainer`: `#26211D`
  - `surfaceContainerHigh`: `#312B26`
  - `onSurface`: `#F4EFE8` (14.9:1 on `#171412`)
  - `onSurfaceVariant`: `#CBC2B8` (9.8:1 on `#171412`)
- **Semantic Accents:**
  - **Primary (Kiln Terracotta):** Light `#C2410C` (`onPrimary` `#FFFFFF`), Dark `#FF8A5B` (`onPrimary` `#3E1000`)
  - **Secondary (Cedar Sage):** Light `#2D6A4F` (`onSecondary` `#FFFFFF`), Dark `#74C69D` (`onSecondary` `#072B1A`)
  - **Tertiary (Oiled Brass):** Light `#8A5A19` (`onTertiary` `#FFFFFF`), Dark `#E2B066` (`onTertiary` `#2E1B00`)
  - **Error (Brick Crimson):** Light `#B3261E` (`onError` `#FFFFFF`), Dark `#F2B8B5` (`onError` `#601410`)
- **Material You Dynamic Color:** Supported as an optional toggle in Settings (`false` by default so the HearthCycle palette leads on first impression).

## 3. Typography Pairing (`res/font/`)
- **Display / Headline / Title:** `Bitter` (`bitter_regular.ttf`) — authoritative slab-serif almanac headings.
- **Body / UI Labels:** `Manrope` (`manrope_regular.ttf`) — crisp geometric humanist legibility down to small badges and 150% font scaling.
- **Technical Specs / Numbers:** `JetBrains Mono` (`jetbrains_mono_regular.ttf`) with `fontFeatureSettings = "tnum"` on all RUL percentages, filter dimensions (`16x25x1`), model/serial codes, countdown days, and CapEx totals.

## 4. Signature Interactive Compose `Canvas` Controls
1. **Radial Seasonal Home-Care Wheel (`SeasonalAlmanacWheelCanvas`):** 4-quadrant interactive dial (Spring, Summer, Autumn, Winter) with concentric task density pips, an active-season terracotta indicator arc, center completion gauge, and direct tap selection with `HapticFeedbackType.TextHandleMove`.
2. **Component Remaining-Useful-Life Gauges (`ComponentRulGaugeCanvas`):** Tactile segmented lifespan bars with brass tick marks for HVAC, Anode Rod, Roof, and Sump Pump, color-banded by remaining health (`>= 45%` Cedar Sage, `20–44%` Oiled Brass, `< 20%` Kiln Terracotta).

## 5. UX Navigation Paradigm & Native Android Superpowers
- **Navigation:** Seasonal Dial & System-Zone Kanban (Almanac / Systems / Binder) with CameraX + Gemini 2.5 Flash Nameplate Spec Sheet, custom `statusBarsPadding()` almanac top bar, and instant zero-login cold start.
- **Native Superpowers:**
  1. **Actionable Maintenance Notifications:** Exact consumable/part size in body + inline **"Mark Done"** and **"Snooze 7d"** notification action buttons processed cleanly via `BroadcastReceiver`.
  2. **Jetpack Glance Home Widget:** Resizable Next-3-Tasks Home Widget styled in warm almanac tokens.

## 6. Accessibility & Layout Resilience
- Edge-to-edge (`enableEdgeToEdge()`) with explicit `WindowInsets` on top bars, bottom sheets, and dialogs.
- Minimum `48.dp` touch targets across all controls; `fontScale` up to `1.5x` tested without clipping via flexible wrapping (`FlowRow` / `heightIn` / scrollable containers).
- Semantic `testTagsAsResourceId = true` on root Compose container and every `ModalBottomSheet` / `AlertDialog` content root.
