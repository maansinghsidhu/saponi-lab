# Datenschutzrichtlinie — SaponiLab

**Datum des Inkrafttretens:** 27. Dezember 2026  
**Anwendung:** SaponiLab (`com.northfield.saponilab`)  
**Entwickler:** Northfield Software LTD  
**Eingetragene Adresse:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com

---

## 1. Offline-First-Architektur

SaponiLab ist als ein **Offline-First** botanisches Seifen- und Kerzenrezepturregister konzipiert. Alle Kernfunktionen – einschließlich Saponifikations-Laugenberechnungen (NaOH, KOH, Dual-Laugen-Hybride), 86-Öl-Fettsäureprofilierung, Kerzen-Duftstoff-Skalierung, Reifereigestell-Countdowns, Einheits-COGS-Berechnungen, Glance-Startbildschirm-Widgets, CSV/JSON-Backups und druckbaren Werkbankkarten – arbeiten lokal auf Ihrem Android-Gerät, ohne eine Internetverbindung oder ein Benutzerkonto zu erfordern.

## 2. Lokal auf Ihrem Gerät gespeicherte Daten

Standardmäßig werden Ihre gespeicherten Rezepturen, benutzerdefinierten Öl-/Wachsspezifikationen, Reifungsstartdaten und Ateliereinstellungen (Atelier-Markenname, Massen-/Temperatureinheiten, Währungssymbol und Themeneinstellungen) ausschließlich im lokalen Android-Speicher (Room SQLite-Datenbank und Jetpack DataStore) innerhalb der privaten Anwendungssandbox von SaponiLab gespeichert.

- **Keine Werbe-SDKs:** SaponiLab enthält keine Werbenetzwerke von Drittanbietern oder Verhaltens-Tracker.
- **Kein Datenverkauf:** Northfield Software LTD verkauft, vermietet oder teilt Ihre Rezepturen oder persönlichen Daten niemals mit Datenbrokern.

## 3. Optionaler KI-SDS- & IFRA-Dokumentenscanner (Atelier Pro)

Wenn Sie **Atelier Pro** freischalten und sich dafür entscheiden, ein Sicherheitsdatenblatt (SDS) eines Lieferanten, einen IFRA-Zertifikatsauszug oder eine Inhaltsstoffrechnung zu scannen:

- **Berechtigungsfreie Fotoauswahl:** SaponiLab verwendet den Android-System-Foto-Picker (`PickVisualMedia`), sodass die App niemals einen uneingeschränkten Zugriff auf Ihre Fotobibliothek oder den Kamerapspeicher anfordert.
- **Ephemere Verarbeitung:** Nur der konkrete Textauszug oder das Dokumentenfoto, das Sie explizit übermitteln, wird per TLS an **Firebase AI Logic (Gemini 2.5 Flash)** übertragen, ausschließlich um strukturierte Formulierungssicherheitsfelder zu extrahieren (maximale hautverträgliche Einsatzmenge, Kerzeneinsatzmenge, Flammpunkt und Stückkosten). SaponiLab speichert hochgeladene SDS-Bilder nicht auf externen Servern.

## 4. Optionales Cloud-Studio-Backup & Multi-Device-Sync (Atelier Pro)

Die Cloud-Synchronisierung ist streng **optional**:

- Wenn Sie sich über den Android Credential Manager für **Mit Google anmelden** entscheiden, authentifiziert SaponiLab Ihr Konto über **Firebase Authentication** unter Verwendung eines isolierten Identity Platform-Tenants (`saponi-lab-4km8q`).
- Wenn Sie auf **In die Cloud sichern** tippen, werden Ihre gespeicherten Chargeneinträge während der Übertragung verschlüsselt (HTTPS/TLS) und unter Ihrer authentifizierten Benutzer-ID (`users/{uid}/batches`) in einer isolierten Cloud Firestore-Datenbank (`saponi-lab`) gespeichert.
- Sie können sich jederzeit unter **Atelier Pro -> Optionale Cloud-Atelier-Synchronisierung** abmelden oder die dauerhafte Löschung von in der Cloud synchronisierten Datensätzen per E-Mail an `maanindersinghsidhu@gmail.com` beantragen.

## 5. Google Play Billing

Optionale **Atelier Pro**-Abonnements und lebenslange Freischaltungen werden direkt über **Google Play Billing** abgewickelt. Northfield Software LTD erhält oder speichert niemals Ihre Kreditkartennummern, Bankdaten oder Zahlungsanmeldeinformationen.

## 6. Ihre Rechte & Datenlöschung

- **Lokale Daten:** Sie können einzelne gespeicherte Chargen im Bereich Reifung & COGS löschen oder alle lokalen App-Daten jederzeit über **Android-Einstellungen -> Apps -> SaponiLab -> Speicher -> Daten löschen** (oder durch Deinstallieren der App) löschen.
- **Cloud-Daten & Anfragen:** Um Zugang zu oder die Löschung von optionalen Cloud-Backup-Daten anzufordern oder für datenschutzbezogene Fragen gemäß UK GDPR / EU GDPR / CCPA wenden Sie sich an **Northfield Software LTD** unter `maanindersinghsidhu@gmail.com`.
