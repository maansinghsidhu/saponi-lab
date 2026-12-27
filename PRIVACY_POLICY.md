# Privacy Policy — SaponiLab

**Effective Date:** December 27, 2026  
**Application:** SaponiLab (`com.northfield.saponilab`)  
**Developer:** Northfield Software LTD  
**Registered Address:** 89 Queens Head Road, Birmingham, United Kingdom  
**Contact Email:** maanindersinghsidhu@gmail.com

---

## 1. Offline-First Architecture

SaponiLab is designed as an **offline-first** botanical soap and candle formulation ledger. All core features—including saponification lye calculations (NaOH, KOH, dual-lye hybrids), 86-oil fatty-acid profiling, candle fragrance load scaling, cure-rack countdowns, unit COGS calculations, Glance home screen widgets, CSV/JSON backups, and printable bench cards—operate locally on your Android device without requiring an internet connection or user account.

## 2. Data Stored Locally on Your Device

By default, your saved formulations, custom oil/wax specifications, cure start dates, and studio preferences (studio brand name, mass/temperature units, currency symbol, and theme settings) are stored exclusively in local Android storage (Room SQLite database and Jetpack DataStore) within SaponiLab's private application sandbox.

- **Zero Advertising SDKs:** SaponiLab contains no third-party advertising networks or behavioral trackers.
- **Zero Data Selling:** Northfield Software LTD never sells, rents, or shares your formulations or personal information with data brokers.

## 3. Optional AI SDS & IFRA Document Scanner (Atelier Pro)

If you unlock **Atelier Pro** and choose to parse a supplier Safety Data Sheet (SDS), IFRA certificate excerpt, or ingredient invoice:

- **Zero-Permission Photo Selection:** SaponiLab uses the system Android Photo Picker (`PickVisualMedia`), so the app never requests broad access to your photo library or camera storage.
- **Ephemeral Processing:** Only the specific text excerpt or document photo you explicitly submit is transmitted over TLS to **Firebase AI Logic (Gemini 2.5 Flash)** solely to extract structured formulation safety fields (maximum skin-safe load, candle load, flashpoint, and unit cost). SaponiLab does not retain uploaded SDS images on external servers.

## 4. Optional Cloud Studio Backup & Multi-Device Sync (Atelier Pro)

Cloud synchronization is strictly **opt-in**:

- If you choose **Sign In with Google** via Android Credential Manager, SaponiLab authenticates your account through **Firebase Authentication** using an isolated Identity Platform tenant (`saponi-lab-4km8q`).
- When you tap **Backup to Cloud**, your saved batch records are encrypted in transit (HTTPS/TLS) and stored under your authenticated user ID (`users/{uid}/batches`) in an isolated Cloud Firestore database (`saponi-lab`).
- You may sign out at any time from **Atelier Pro -> Optional Cloud Studio Sync** or request permanent deletion of cloud-synced records by emailing `maanindersinghsidhu@gmail.com`.

## 5. Google Play Billing

Optional **Atelier Pro** subscriptions and lifetime unlocks are processed directly by **Google Play Billing**. Northfield Software LTD never receives or stores your credit card numbers, bank details, or payment credentials.

## 6. Your Rights & Data Deletion

- **Local Data:** You can delete individual saved batches inside the Cure & COGS workspace or erase all local app data at any time via **Android Settings -> Apps -> SaponiLab -> Storage -> Clear Data** (or by uninstalling the application).
- **Cloud Data & Inquiries:** To request access to or deletion of optional cloud backup data, or for any privacy question under UK GDPR / EU GDPR / CCPA, contact **Northfield Software LTD** at `maanindersinghsidhu@gmail.com`.
