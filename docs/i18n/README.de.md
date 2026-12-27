# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) ist ein Offline-Botanik-Apotheken-Register und ein Präzisions-Rezepturrechner für handwerkliche Seifen- und Kerzenhersteller.

---

## Hauptfunktionen

### 1. Saponifikationsrechner (Seife)
- **NaOH-, KOH- & Zweifach-Laugen-Unterstützung**: Formulieren Sie Kalt- und Warmverfahrens-Chargen mit absoluter chemischer Präzision.
- **Über 85 Basisöle**: Umfassende Öldatenbank mit automatischer Fettsäureprofilierung.
- **6-Achsen-Seifenstück-Gleichgewicht-Radar**: Visualisieren Sie Seifeneigenschaften sofort (Härte, Reinigung, Pflege, Schaum, Cremigkeit, Jodwert).
- **Überfettungs- & Wasserrabatte**: Vollständig anpassbare Wasser-Öl-Verhältnisse und Überfettungsprozentsätze.

### 2. Kerzen-Rezepturstudio
- **Duftstoff-Einsatz-Berechnung**: Exakte Wachs-Duft-Verhältnisse ($W = T / (1 + f)$).
- **Mehrfache-Gefäß-Skalierung**: Skalieren Sie Wachs- und Dochtgewichte nahtlos über mehrere Formen hinweg.
- **Wachs-Gießtemperatur-Anleitungen**: Referenzdaten für über 14 Wachsfamilien (Soja, Bienenwachs, Paraffin, Kokos, Palm).

### 3. Native Android-Superkräfte
- **Reifereigestell-Countdown-Widget (Glance)**: Überwachen Sie Reifungs-Countdowns für aktive Seifen- und Kerzenchargen direkt auf Ihrem Startbildschirm.
- **Schnelleinstellungs-Kachel (Quick Settings Tile)**: Starten Sie Chargen-Timer sofort.
- **App-Verknüpfungen**: Starten Sie neue Seifen- oder Kerzenrezepturen schnell über Ihren Launcher.

### 4. Geschäfts- & Export-Tools
- **Chargen-COGS-Register**: Verfolgen Sie Stückkosten von Ölen, Lauge, Duftölen und Verpackungen.
- **Margenkalkulation**: Berechnen Sie Groß- und Einzelhandelspreise mit vorgeschlagenen Aufschlägen.
- **Exportieren**: Exportieren Sie Formeln und Chargenprotokolle als CSV, JSON und druckbare Werkbankkarten.

### 5. Atelier Pro (Optionales Upgrade)
- **KI-SDS- & IFRA-Scanner**: Angetrieben von Gemini 2.5 Flash zur Analyse von Duftstoff-Sicherheitsdatenblättern.
- **Gebrandete Atelier-INCI-Blätter**: Generieren Sie professionelle INCI-Rezeptur-PDFs.
- **Multi-Device-Sync**: Sicheres Cloud-Backup über Firebase Firestore.

---

## Datenschutz & Offline-Garantie
- **100 % Offline-First**: Kernberechnungen und Chargenregister erfordern keine Internetverbindung.
- **Keine Werbung**: Saubere, ablenkungsfreie Handwerker-Arbeitsumgebung.
- **Kein Zwangsanmelden**: Sofort nutzbar ohne Kontoregistrierungszwang.

---

## Kompilierung aus dem Quellcode

```bash
# Repository in D:\App Factory\apps\saponi-lab klonen oder öffnen
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Lizenz
Lizenziert unter der **Apache License 2.0**. Entwickelt von **Northfield Software LTD**.
