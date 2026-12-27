# SaponiLab — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Brand & Design Archetype
- **Archetype:** *Botanical Apothecary Editorial*
- **Mood:** Warm natural linen ledger paper, pressed-herbarium olive ink, warm terracotta wax accents, crisp hairline rules, and high-precision monospace chemist readouts. Built to feel like a calm, tactile studio formulation bench — never a generic purple Material dashboard or cramped spreadsheet wrapper.

## 2. Navigation Paradigm (Bespoke)
- **Dual-Pane Formulation Ledger & Live Safety Gauge Deck:**
  - **Live Safety Gauge Deck:** Always-visible top summary deck (or persistent right-hand analytical pane on medium/expanded `>= 600.dp` widths) showing the live **6-Axis Formulation Radar Canvas**, real-time NaOH/KOH/Water or Wax/Fragrance weights, safety threshold badges, and active cure countdown.
  - **Formulation Ledger Workspace:** Clean segmented studio mode rail (`Formulate`, `Curing & COGS`, `Library & AI`, `Atelier Pro`) with generous breathing room, `48.dp+` touch targets, and instant cold start with zero login wall.

## 3. Verified Light & Dark Color System (`>= 4.5:1` WCAG AA Contrast)
- **Light Mode (Botanical Linen):**
  - `background` / `surface`: `#FAF7F0` (Warm Apothecary Paper)
  - `surfaceContainerLow`: `#F2ECE0` · `surfaceContainer`: `#EAE2D2` · `surfaceContainerHigh`: `#E1D7C4`
  - `onSurface`: `#1C1B17` (14.8:1 contrast on `#FAF7F0`)
  - `onSurfaceVariant`: `#4E4B42` (7.9:1 contrast on `#FAF7F0`)
  - `primary`: `#4A5F41` (Pressed Sage Olive; `#FFFFFF` on `#4A5F41` = 6.7:1)
  - `primaryContainer`: `#D4E3CA` (`onPrimaryContainer`: `#172512` = 10.6:1)
  - `secondary`: `#965034` (Kiln Terracotta; `#FFFFFF` on `#965034` = 5.6:1)
  - `secondaryContainer`: `#F7DDD1` (`onSecondaryContainer`: `#381709` = 10.2:1)
  - `tertiary`: `#5C7352` (Botanical Leaf Accent)
  - `outline`: `#7A7568` · `outlineVariant`: `#CEC7B6`
  - `error`: `#9E2A2B` (`onError`: `#FFFFFF` = 7.2:1)
- **Dark Mode (Apothecary Night Bench):**
  - `background` / `surface`: `#181612` (Charred Walnut)
  - `surfaceContainerLow`: `#211E18` · `surfaceContainer`: `#2A261F` · `surfaceContainerHigh`: `#353027`
  - `onSurface`: `#F4EFE6` (14.6:1 contrast on `#181612`)
  - `onSurfaceVariant`: `#C7C0B2` (9.1:1 contrast on `#181612`)
  - `primary`: `#94B486` (`onPrimary`: `#162112` = 7.9:1)
  - `primaryContainer`: `#34472D` (`onPrimaryContainer`: `#D9E9D0` = 9.4:1)
  - `secondary`: `#DF9373` (`onSecondary`: `#2A1308` = 7.2:1)
  - `secondaryContainer`: `#5E3220` (`onSecondaryContainer`: `#FADFD3` = 9.6:1)
  - `error`: `#F28B82` (`onError`: `#3B0909`)
- **Material You Dynamic Color:** Optional toggle in Atelier Pro / Settings, defaulting to `false` so the Botanical Apothecary Editorial identity is preserved at first launch.

## 4. Typography & Tabular Numerals
- **Display / Editorial Headers:** `FontFamily.Serif` with tight editorial tracking (`-0.25.sp`) and generous line height (`1.25x`).
- **Body & Controls:** `FontFamily.SansSerif` with clear scannability and `150%` (`1.5x`) `fontScale` resilience (wrapping layouts, `FlowRow` chips, no fixed-height text clipping).
- **Numeric Weights & Chemistry Readouts:** `FontFamily.Monospace` with `fontFeatureSettings = "tnum"` on every gram, ounce, percentage, temperature, INS, and COGS currency readout.

## 5. Signature Interactive Compose `Canvas`
- **6-Axis Formulation Radar & Tactile Gauge Handles (`FormulationRadarCanvas`):**
  - Hexagonal radar chart with concentric equilibrium bands and animated formulation polygon.
  - **Soap Mode:** Hardness, Cleansing, Conditioning, Bubbly, Creamy, INS Equilibrium + live draggable Superfat % (`0–20%`) & Lye Concentration % (`25–45%`) handles with `HapticFeedbackType.TextHandleMove`.
  - **Candle Mode:** Cold Throw, Hot Throw, Melt-Pool Stability, Scent Headroom, Surface Smoothness, Burn Cleanliness + live draggable Fragrance Load % (`0–12%`) handle with wax-ceiling warning zones.

## 6. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`CureRackWidget`):** Displays active soap cure-rack countdowns (`Days Remaining` + cure-ready date) and candle cure windows, updating automatically whenever batches are saved or logged.
2. **Quick Settings Tile (`FreshBatchTileService`):** One-tap launch from Android Quick Settings directly into a fresh batch cure timer.
3. **App Shortcuts (`shortcuts.xml`):** Instant launcher shortcuts for **New Soap Batch** and **New Candle Pour**.
