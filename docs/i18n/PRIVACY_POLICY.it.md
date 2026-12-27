# Informativa sulla Privacy — SaponiLab

**Data di Entrata in Vigore:** 27 dicembre 2026  
**Applicazione:** SaponiLab (`com.northfield.saponilab`)  
**Sviluppatore:** Northfield Software LTD  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**Email di Contatto:** maanindersinghsidhu@gmail.com

---

## 1. Architettura Offline-First

SaponiLab è progettato come registro apotecario botanico di saponi e candele **offline-first**. Tutte le funzionalità principali—inclusi calcoli di saponificazione (NaOH, KOH, ibridi doppia-soda), profilatura degli acidi grassi di 86 oli, scalatura del carico di fragranza per candele, conti alla rovescia di stagionatura, calcoli COGS unitari, widget Glance per la schermata iniziale, backup CSV/JSON e schede da banco stampabili—funzionano localmente sul tuo dispositivo Android senza richiedere una connessione internet o un account utente.

## 2. Dati Memorizzati Localmente sul Tuo Dispositivo

Per impostazione predefinita, le formulazioni salvate, le specifiche personalizzate di oli/cere, le date di inizio stagionatura e le preferenze dello studio (nome del marchio, unità di massa/temperatura, simbolo di valuta e impostazioni del tema) vengono memorizzati esclusivamente nella memoria locale Android (database SQLite Room e Jetpack DataStore) all'interno del sandbox privato dell'applicazione SaponiLab.

- **Zero SDK Pubblicitari:** SaponiLab non contiene reti pubblicitarie di terze parti o tracker comportamentali.
- **Zero Vendita di Dati:** Northfield Software LTD non vende, affitta o condivide mai le tue formulazioni o informazioni personali con broker di dati.

## 3. Scanner di Documenti SDS & IFRA IA Opzionale (Atelier Pro)

Se sblocchi **Atelier Pro** e scegli di analizzare una Scheda di Sicurezza (SDS) del fornitore, un estratto di certificato IFRA o una fattura di ingredienti:

- **Selezione Foto Senza Permessi Invasivi:** SaponiLab utilizza il selettore foto Android di sistema (`PickVisualMedia`), quindi l'app non richiede mai l'accesso completo alla libreria foto o alla memoria della fotocamera.
- **Elaborazione Effimera:** Solo lo specifico estratto di testo o la foto del documento che inviasse esplicitamente viene trasmesso tramite TLS a **Firebase AI Logic (Gemini 2.5 Flash)** esclusivamente per estrarre campi di sicurezza strutturati (carico massimo sicuro per la pelle, carico per candele, punto di infiammabilità e costo unitario). SaponiLab non conserva le immagini SDS caricate su server esterni.

## 4. Backup Cloud Studio Opzionale & Sincronizzazione Multi-Dispositivo (Atelier Pro)

La sincronizzazione cloud è rigorosamente **opzionale**:

- Se scegli **Accedi con Google** tramite Android Credential Manager, SaponiLab autentica il tuo account tramite **Firebase Authentication** utilizzando un tenant isolato di Identity Platform (`saponi-lab-4km8q`).
- Quando tocchi **Backup sul Cloud**, i record dei tuoi lotti salvati vengono crittografati in transito (HTTPS/TLS) e memorizzati sotto il tuo ID utente autenticato (`users/{uid}/batches`) in un database Cloud Firestore isolato (`saponi-lab`).
- Puoi disconnetterti in qualsiasi momento da **Atelier Pro -> Sincronizzazione Cloud Studio Opzionale** o richiedere la cancellazione permanente dei record sincronizzati nel cloud inviando un'email a `maanindersinghsidhu@gmail.com`.

## 5. Google Play Billing

Gli abbonamenti opzionali **Atelier Pro** e gli sblocchi a vita vengono elaborati direttamente da **Google Play Billing**. Northfield Software LTD non riceve né memorizza mai i numeri delle tue carte di credito, dettagli bancari o credenziali di pagamento.

## 6. I Tuoi Diritti & Cancellazione dei Dati

- **Dati Locali:** Puoi eliminare singoli lotti salvati all'interno dell'area di lavoro Stagionatura & COGS o cancellare tutti i dati locali dell'app in qualsiasi momento tramite **Impostazioni Android -> App -> SaponiLab -> Memoria -> Cancella Dati** (o disinstallando l'applicazione).
- **Dati Cloud & Richieste:** Per richiedere l'accesso o la cancellazione dei dati di backup cloud opzionali, o per qualsiasi domanda sulla privacy ai sensi del UK GDPR / GDPR UE / CCPA, contatta **Northfield Software LTD** all'indirizzo `maanindersinghsidhu@gmail.com`.
