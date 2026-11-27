# 🕌 Salati (صلاتي) — Application Android (Prières, Qibla, Coran & Ahadith)

**Salati** est une application mobile Android native développée en **Kotlin & Jetpack Compose** (Material 3) fonctionnant **hors-ligne** (*offline-first*).

---

## ✨ Fonctionnalités incluses

1. **Horaires de Prière (Salat)**
   - Calcul astronomique local hors-ligne (`batoulapps/adhan`) avec support des conventions : **Maroc (Ministère des Habous)**, **MWL**, **Umm Al-Qura**, **UOIF (France)**, **Égypte**, **ISNA**.
   - Détection GPS automatique + sélecteur intégré de villes (Casablanca, Rabat, Marrakech, Fès, Tanger, Agadir, La Mecque, Médine, Paris, Bruxelles, Montréal, etc.).
   - Compte à rebours en temps réel avant la prochaine prière + calendrier Hégirien.
   - Notifications d'appel à la prière configurables par prière.

2. **Boussole Qibla**
   - Orientation précise en temps réel vers la Kaaba (La Mecque) via les capteurs magnétiques et accéléromètres du téléphone, avec calcul de distance et indicateur visuel d'alignement.

3. **Le Saint Coran (Al-Quran)**
   - Index complet des **114 Sourates** (noms en arabe et français, signification, lieu de révélation, nombre de versets).
   - Texte arabe (*Uthmani*) et traduction française intégrés hors-ligne pour Al-Fatiha, Al-Kahf, Ya-Sin, Al-Mulk et tout le *Juz Amma* (sourates 93 à 114), avec téléchargement et mise en cache locale automatique pour l'ensemble des 114 sourates.
   - Lecteur audio intégré (récitation de **Mishary Rashid Alafasy**), réglage de la taille de police et sauvegarde automatique de la dernière sourate lue.

4. **Ahadith Nabaouiya & Adhkar (Citadelle du Musulman)**
   - Sélection authentique de hadiths (*Les 40 Hadiths d'An-Nawawi*, *Sahih Al-Bukhari*, *Sahih Muslim*) en arabe et français avec recherche, favoris et partage.
   - Invocations quotidiennes (*Matin, Soir, Après la prière, Sommeil, Voyage*) et compteur **Tasbih** interactif.

---

## 🚀 Comment obtenir le fichier `Salati.apk` prêt à installer (en 3 minutes, sans installer Android Studio)

Ce projet contient un workflow **GitHub Actions** (`.github/workflows/build-apk.yml`) qui compile automatiquement l'APK dans le cloud :

1. Créez un compte gratuit sur **[github.com](https://github.com)** (si vous n'en avez pas déjà un).
2. Cliquez sur **New repository** (Nouveau dépôt), nommez-le `Salati`, puis cliquez sur **Create repository**.
3. Décompressez cette archive `Salati-Android.zip` sur votre ordinateur, puis glissez-déposez tous les fichiers et dossiers dans votre dépôt GitHub (via *uploading an existing file* — veillez à bien inclure le dossier caché `.github`).
4. Cliquez sur **Commit changes**.
5. Allez dans l'onglet **Actions** de votre dépôt GitHub : la compilation démarre automatiquement (environ 2 à 3 minutes).
6. Une fois la coche verte ✅ affichée, cliquez sur le workflow terminé et téléchargez **`Salati-APK`** dans la section **Artifacts**.
7. Décompressez le fichier téléchargé pour obtenir **`Salati.apk`**, transférez-le sur votre téléphone Android et installez-le !

---

## 💻 Compilation locale (Optionnel — Android Studio)

1. Ouvrez le dossier `Salati-Android` dans **Android Studio (Ladybug ou plus récent)**.
2. Laissez Gradle synchroniser les dépendances (JDK 17 requis).
3. Allez dans le menu **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
