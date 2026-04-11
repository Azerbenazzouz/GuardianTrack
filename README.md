# GuardianTrack

Application Android Kotlin (MVVM) pour surveiller les chutes, enregistrer les incidents localement et synchroniser vers une API.

## Stack technique

- Kotlin
- ViewBinding + Fragments
- Hilt (injection de dependances)
- Room (base locale)
- DataStore (preferences)
- Retrofit + OkHttp (reseau)
- WorkManager (taches differees)
- Foreground Service (surveillance capteur)

## Prerequis

- Android Studio recent
- SDK Android 34
- JDK 17+ (ou JBR Android Studio)

## Configuration locale

1. Verifier le fichier `local.properties` a la racine:

```properties
API_BASE_URL=https://your-api-url.mockapi.io/api/v1/
```

2. Synchroniser le projet Gradle dans Android Studio.

## Lancer l'application

- Build debug:

```bash
./gradlew :app:assembleDebug
```

- Installer sur un appareil/emulateur depuis Android Studio.

## Architecture (packages)

- `data/local`: Room + DataStore
- `data/remote`: Retrofit + DTO + resultat reseau
- `data/repository`: orchestration data sources
- `di`: modules Hilt
- `service`: surveillance accelerometre en foreground
- `receiver`: batterie faible + boot completed
- `worker`: sync incidents + restart service
- `provider`: content provider contacts d'urgence
- `ui`: activity principale + fragments dashboard/history/settings

## Notes

- Le service de surveillance enregistre les incidents de type FALL.
- Le bouton d'alerte manuelle enregistre un incident de type MANUAL.
- Le mode SMS est expose dans les settings (mode simulation).
- L'icone de notification est definie dans `app/src/main/res/drawable/ic_notification.xml`.
