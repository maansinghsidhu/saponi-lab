# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) è un registro apotecario botanico offline-first e un calcolatore di formulazione di precisione costruito per saponifici artigianali e produttori di candele.

---

## Caratteristiche Principali

### 1. Calcolatore di Saponificazione (Sapone)
- **Supporto NaOH, KOH e Doppia-Soda**: Formula lotti a freddo e a caldo con assoluta precisione chimica.
- **Oltre 85 Oli Base**: Database completo di oli con profilatura automatica degli acidi grassi.
- **Radar di Qualità a 6 Assi**: Visualizza istantaneamente le caratteristiche della saponetta (durezza, detersione, condizionamento, schiuma ricca, cremosità, indice di iodio).
- **Sconto Superfat & Acqua**: Rapporti acqua-olio e percentuali di superfat completamente personalizzabili.

### 2. Studio di Formulazione Candele
- **Calcolo Carico Fragranza**: Rapporti esatti cera-fragranza ($W = T / (1 + f)$).
- **Scalatura Multi-Vaso**: Scala pesi di cera e stoppini senza interruzioni su più stampi.
- **Guide Temperatura di Colata**: Dati di riferimento su oltre 14 famiglie di cere (soia, cera d'api, paraffina, cocco, palma).

### 3. Superpoteri Android Nativi
- **Widget Countdown Rastrelliera (Glance)**: Monitora il conto alla rovescia di stagionatura per lotti attivi direttamente sulla schermata iniziale.
- **Tile Quick Settings**: Avvia istantaneamente i timer dei lotti.
- **Scorciatoie App**: Avvia rapidamente nuove formulazioni di sapone o candele dal launcher.

### 4. Strumenti Aziendali & di Esportazione
- **Registro COGS del Lotto**: Tieni traccia dei costi unitari di oli, soda, oli profumati e imballaggi.
- **Prezzi di Margine**: Calcola prezzi all'ingrosso e al dettaglio con ricarichi suggeriti.
- **Esportazione**: Esporta formule e registri lotti in CSV, JSON e schede da banco stampabili.

### 5. Atelier Pro (Aggiornamento Opzionale)
- **Scanner IA SDS & IFRA**: Alimentato da Gemini 2.5 Flash per analizzare le schede di sicurezza delle fragranze.
- **Fogli INCI di Studio Firmati**: Genera fogli di formulazione PDF professionali.
- **Sincronizzazione Multi-Dispositivo**: Backup cloud sicuro tramite Firebase Firestore.

---

## Privacy & Garanzia Offline
- **100% Offline-First**: Calcoli principali e registro lotti non richiedono alcuna connessione Internet.
- **Zero Annunci**: Spazio di lavoro artigianale pulito e senza distrazioni.
- **Nessun Accesso Forzato**: Utilizza istantaneamente senza barriere di registrazione account.

---

## Compilazione dal Sorgente

```bash
# Clona o apri il repository in D:\App Factory\apps\saponi-lab
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Licenza
Concesso in licenza sotto la **Licenza Apache 2.0**. Sviluppato da **Northfield Software LTD**.
