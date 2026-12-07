# Zero Lite Player

Projet Android natif (Java) indépendant inspiré de l'usage général de Zero Lite. Il ne contient pas le code propriétaire de l'APK fourni.

## Fonctions
- Saisie/collage d'un lien vidéo.
- Réception d'un lien partagé depuis une autre application Android.
- Lecture des liens Facebook publics via le lecteur vidéo intégré Facebook (WebView).
- Lecture des URL vidéo directes compatibles (MP4, HLS/M3U8) avec AndroidX Media3 ExoPlayer.

## Limites importantes
- L'application ne contourne pas les protections Facebook et n'extrait pas les flux privés.
- Les vidéos privées, supprimées, géobloquées ou nécessitant une session peuvent ne pas être lisibles.
- Les liens Facebook sont rendus dans le lecteur officiel intégré; la lecture dépend de Facebook et de ses règles.

## Compilation
Ouvrir ce dossier dans Android Studio (JDK 17, Android SDK 35), laisser Gradle synchroniser, puis :

```bash
gradle assembleDebug
```

APK généré : `app/build/outputs/apk/debug/app-debug.apk`.

## Compilation Docker
Le Dockerfile utilise l'image Android SDK officielle et produit l'APK debug dans `app/build/outputs/apk/debug/`.
