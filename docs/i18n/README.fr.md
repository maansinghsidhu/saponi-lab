# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) est un registre d\'apothicairerie botanique hors ligne et un calculateur de formulation de précision conçu pour les savonniers et artisans ciriers.

---

## Fonctionnalités Clés

### 1. Calculateur de Saponification (Savon)
- **Prise en charge NaOH, KOH et double soude** : Formulez des lots en saponification à froid et à chaud avec une précision chimique absolue.
- **Plus de 85 huiles de base** : Base de données complète d\'huiles avec profil d\'acides gras automatique.
- **Radar de qualité de pain à 6 axes** : Visualisez instantanément les caractéristiques du pain (dureté, nettoyage, conditionnement, mousse, crémeux, indice d\'iode).
- **Surgraissage et remises en eau** : Rapports eau/huile et pourcentages de surgraissage entièrement personnalisables.

### 2. Studio de Formulation de Bougies
- **Calcul de charge de parfum** : Rapports cire/parfum exacts ($W = T / (1 + f)$).
- **Mise à l\'échelle multi-récipients** : Ajustez les poids de cire et de mèche en toute transparence sur plusieurs moules.
- **Guides de température de coulée de cire** : Données de référence sur plus de 14 familles de cires (soja, abeille, paraffine, coco, palme).

### 3. Superpouvoirs Natifs Android
- **Widget de compte à rebours de grille de cure (Glance)** : Suivez les comptes à rebours de cure des lots de savons et bougies directement sur votre écran d\'accueil.
- **Tuile de Paramètres Rapides (Quick Settings Tile)** : Lancez instantanément des minuteurs de lot.
- **Raccourcis d\'applications** : Créez rapidement de nouvelles formulations de savons ou bougies depuis votre lanceur.

### 4. Outils Commerciaux et d'Exportation
- **Registre des COGS de lots** : Suivez les coûts unitaires des huiles, de la soude, des huiles de fragrance et des emballages.
- **Tarification des marges** : Calculez les prix de gros et de détail avec des coefficients suggérés.
- **Exportation** : Exportez formules et registres de lots en CSV, JSON et fiches d\'atelier imprimibles.

### 5. Atelier Pro (Mise à Niveau Optionnelle)
- **Scanner IA SDS & IFRA** : Propulsé par Gemini 2.5 Flash pour analyser les fiches de sécurité des parfums.
- **Fiches INCI d\'Atelier Personnalisées** : Générez des fiches de formulation professionnelles en PDF.
- **Synchronisation multi-appareils** : Sauvegarde cloud sécurisée via Firebase Firestore.

---

## Confidentialité et Garantie Hors Ligne
- **100 % hors ligne** : Les calculs principaux et le registre de lots ne nécessitent aucune connexion Internet.
- **Zéro publicité** : Espace de travail artisanal épuré et sans distraction.
- **Pas de connexion obligatoire** : Utilisez l\'application instantanément sans mur de compte.

---

## Compilation depuis le Code Source

```bash
# Clonez ou ouvrez le dépôt dans D:\App Factory\apps\saponi-lab
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Licence
Distribué sous **Licence Apache 2.0**. Développé par **Northfield Software LTD**.
