# Politique de Confidentialité — SaponiLab

**Date d\'entrée en vigueur :** 27 décembre 2026  
**Application :** SaponiLab (`com.northfield.saponilab`)  
**Développeur :** Northfield Software LTD  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com

---

## 1. Architecture Hors Ligne (Offline-First)

SaponiLab est conçu comme un registre de formulation botanique hors ligne pour savons et bougies. Toutes les fonctionnalités principales — y compris les calculs de soude pour la saponification (NaOH, KOH, hybrides double soude), le profilage d\'acides gras de 86 huiles, le calcul de charge de parfum pour bougies, les comptes à rebours de grille de cure, les calculs de COGS unitaires, les widgets d\'écran d\'accueil Glance, les sauvegardes CSV/JSON et les fiches d\'atelier imprimibles — fonctionnent localement sur votre appareil Android sans nécessiter de connexion Internet ni de compte utilisateur.

## 2. Données Stockées Localement sur Votre Appareil

Par défaut, vos formulations enregistrées, spécifications personnalisées d\'huiles/cires, dates de début de cure et préférences d\'atelier (nom de la marque, unités de masse/température, symbole monétaire et paramètres de thème) sont stockées exclusivement dans le stockage local Android (base de données Room SQLite et Jetpack DataStore) au sein du bac à sable privé de l'application SaponiLab.

- **Zéro SDK publicitaire :** SaponiLab ne contient aucun réseau publicitaire tiers ni traqueur comportemental.
- **Zéro revente de données :** Northfield Software LTD ne vend, ne loue et ne partage jamais vos formulations ou informations personnelles avec des courtiers en données.

## 3. Scanner de Documents IA SDS & IFRA Optionnel (Atelier Pro)

Si vous débloquez **Atelier Pro** et choisissez d\'analyser une Fiche de Données de Sécurité (SDS) de fournisseur, un extrait de certificat IFRA ou une facture d\'ingrédients :

- **Sélection de photos sans permissions étendues :** SaponiLab utilise le sélecteur de photos Android natif (`PickVisualMedia`), garantissant que l\'application ne demande jamais un accès étendu à votre galerie de photos ou au stockage de votre appareil photo.
- **Traitement éphémère :** Seul l'extrait de texte spécifique ou la photo de document que vous soumettez explicitement est transmis via TLS à **Firebase AI Logic (Gemini 2.5 Flash)** dans le seul but d'extraire les champs de sécurité structurés de la formulation (charge maximale cutanée, charge pour bougies, point d'éclair et coût unitaire). SaponiLab ne conserve pas les images SDS téléchargées sur des serveurs externes.

## 4. Sauvegarde Cloud Optionnelle et Synchronisation Multi-Appareils (Atelier Pro)

La synchronisation dans le cloud est strictement **optionnelle** :

- Si vous choisissez **Se connecter avec Google** via le Gestionnaire de comptes Android (Credential Manager), SaponiLab authentifie votre compte via **Firebase Authentication** en utilisant un locataire isolé Identity Platform (`saponi-lab-4km8q`).
- Lorsque vous appuyez sur **Sauvegarder dans le cloud**, vos enregistrements de lots sont chiffrés en transit (HTTPS/TLS) et stockés sous votre ID utilisateur authentifié (`users/{uid}/batches`) dans une base de données Cloud Firestore isolée (`saponi-lab`).
- Vous pouvez vous déconnecter à tout moment via **Atelier Pro -> Synchronisation cloud d\'atelier optionnelle** ou demander la suppression définitive de vos données cloud en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.

## 5. Facturation Google Play

Les abonnements optionnels **Atelier Pro** et les achats à vie sont traités directement par **Google Play Billing**. Northfield Software LTD ne reçoit ni ne stocke jamais vos numéros de carte de crédit, coordonnées bancaires ou informations de paiement.

## 6. Vos Droits et Suppression des Données

- **Données locales :** Vous pouvez supprimer des lots enregistrés individuellement dans l'espace Cure & COGS ou effacer toutes les données locales de l'application à tout moment via **Paramètres Android -> Applications -> SaponiLab -> Stockage -> Effacer les données** (ou en désinstallant l'application).
- **Données cloud et demandes :** Pour demander l'accès ou la suppression de données de sauvegarde cloud optionnelles, ou pour toute question relative à la confidentialité en vertu du RGPD (Royaume-Uni/UE) ou du CCPA, contactez **Northfield Software LTD** à l'adresse `maanindersinghsidhu@gmail.com`.
