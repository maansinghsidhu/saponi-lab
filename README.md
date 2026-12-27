# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) is an offline-first botanical apothecary ledger and precision formulation calculator built for artisan soap makers and candle crafters.

---

## Key Features

### 1. Saponification Calculator (Soap)
- **NaOH, KOH & Dual-Lye Support**: Formulate cold-process and hot-process batches with absolute chemical precision.
- **85+ Base Oils**: Comprehensive database of oils with automatic fatty acid profiling.
- **6-Axis Bar Quality Radar**: Instantly visualize bar characteristics (hardness, cleansing, conditioning, bubbly, creamy, iodine index).
- **Superfat & Water Discounts**: Fully customizable water-to-oil ratios and superfat percentages.

### 2. Candle Formulation Studio
- **Fragrance Load Calculation**: Exact wax-to-fragrance ratios ($W = T / (1 + f)$).
- **Multi-Vessel Scaling**: Scale wax and wick weights seamlessly across multiple molds.
- **Wax Pour Temperature Guides**: Reference data across 14+ wax families (soy, beeswax, paraffin, coconut, palm).

### 3. Native Android Superpowers
- **Cure-Rack Countdown Widget (Glance)**: Monitor curing countdowns for active soap and candle batches directly on your home screen.
- **Quick Settings Tile**: Instantly launch batch timers.
- **App Shortcuts**: Quick-start new soap or candle formulations from your launcher.

### 4. Business & Export Tools
- **Batch COGS Ledger**: Track unit costs of oils, lye, fragrance oils, and packaging.
- **Margin Pricing**: Calculate wholesale and retail pricing with suggested markups.
- **Exporting**: Export formulas and batch logs to CSV, JSON, and printable bench cards.

### 5. Atelier Pro (Optional Upgrade)
- **AI SDS / IFRA Scanner**: Powered by Gemini 2.5 Flash to parse fragrance safety sheets.
- **Branded Studio INCI Sheets**: Generate professional PDF formulation sheets.
- **Multi-Device Sync**: Secure cloud backup via Firebase Firestore.

---

## Privacy & Offline Guarantee
- **100% Offline-First**: Core calculations and batch ledger require zero internet connection.
- **Zero Ads**: Clean, distraction-free artisan workspace.
- **No Forced Login**: Use instantly without account registration walls.

---

## Building from Source

```bash
# Clone or open repository in D:\App Factory\apps\saponi-lab
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## License
Licensed under the **Apache License 2.0**. Developed by **Northfield Software LTD**.
