# Cart3r Aim Assistant (Android)

Application Android Kotlin avec panneau flottant indépendant.

## Fonctionnalités
- Demande explicite de l'autorisation Android « afficher par-dessus les autres applications ».
- Panneau flottant déplaçable depuis son en-tête.
- Curseur de réglage manuel (0–100), enregistré localement.
- Minuteur de concentration.
- Arrêt du panneau depuis l'application ou le bouton du panneau.

## Limites intentionnelles
Cette application ne capture pas l'écran, ne détecte pas les joueurs, ne déplace pas le viseur, ne simule aucun toucher et n'interagit pas avec OneState RP. C'est un panneau d'aide indépendant, pas un aimbot.

## Construire l'APK
1. Ouvrir ce dossier dans Android Studio (Giraffe ou plus récent).
2. Laisser Gradle synchroniser les dépendances.
3. Choisir **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. L'APK de debug sera généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Installer
- Transférer l'APK sur le téléphone Android.
- Autoriser l'installation depuis cette source si Android le demande.
- Ouvrir l'application, accorder l'autorisation d'affichage par-dessus les autres applications, puis activer le panneau.

## Compatibilité
- Minimum Android 6.0 (API 23).
- Compile SDK 35.
- Kotlin 2.0.20 / Android Gradle Plugin 8.6.1.
