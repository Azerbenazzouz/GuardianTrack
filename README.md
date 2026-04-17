# GuardianTrack

GuardianTrack est une application Android native en Kotlin basee sur MVVM.
Elle detecte des incidents (ex: chute), les stocke localement et les synchronise vers une API distante.

## Fonctionnalites principales

- Surveillance en foreground service avec capteurs
- Enregistrement local des incidents (Room)
- Synchronisation differee offline-first (WorkManager)
- Gestion des preferences utilisateur (DataStore)
- Envoi d'alertes via couche service SMS (mode simulation supporte)
- Exposition securisee des contacts d'urgence via ContentProvider

## Stack technique

- Kotlin
- Fragments + ViewBinding
- Hilt (injection de dependances)
- Room
- DataStore Preferences
- Retrofit + OkHttp
- WorkManager
- Foreground Service

## Prerequis

- Android Studio recent
- Android SDK 34
- JDK 17+

## Configuration locale

Le projet lit l'URL API depuis local.properties.

Ajoutez ou verifiez la cle suivante:

```properties
API_BASE_URL=https://69e1fc3eb1cb62b9f3179b68.mockapi.io/v1/
```

Important:

- Ne pas versionner local.properties (fichier local)
- Creer la ressource MockAPI `incidents` (endpoint final: `https://69e1fc3eb1cb62b9f3179b68.mockapi.io/v1/incidents`)
- Verifier que votre endpoint accepte les requetes JSON attendues

## Commandes utiles

### Windows (PowerShell / CMD)

```bash
./gradlew.bat :app:assembleDebug
./gradlew.bat :app:assembleRelease
./gradlew.bat :app:test
./gradlew.bat :app:connectedAndroidTest
```

### macOS / Linux

```bash
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew :app:test
./gradlew :app:connectedAndroidTest
```

## Lancer l'application

1. Synchroniser Gradle dans Android Studio.
2. Construire le variant debug.
3. Lancer sur emulateur ou appareil physique (API 26+).

## Architecture

Le projet suit une separation MVVM claire:

- app/src/main/java/com/guardian/track/ui
	- Activity + Fragments + ViewModels
- app/src/main/java/com/guardian/track/data/local
	- Room (entities, dao, database) + DataStore
- app/src/main/java/com/guardian/track/data/remote
	- API Retrofit + DTO + resultats reseau
- app/src/main/java/com/guardian/track/data/repository
	- Orchestration des sources locales/distantes
- app/src/main/java/com/guardian/track/service
	- Services techniques (surveillance, localisation, export, sms)
- app/src/main/java/com/guardian/track/worker
	- Jobs WorkManager
- app/src/main/java/com/guardian/track/receiver
	- BroadcastReceivers systeme
- app/src/main/java/com/guardian/track/provider
	- ContentProvider

## Securite et permissions

- Permissions runtime principales: ACCESS_FINE_LOCATION, SEND_SMS, POST_NOTIFICATIONS
- ContentProvider protege par permission personnalisee de niveau signature|privileged
- Demarrage apres boot adapte aux contraintes Android 12+ via WorkManager

## Notes projet

- Les incidents FALL et BATTERY peuvent declencher une alerte d'urgence.
- Les incidents peuvent etre enregistres avec coordonnees sentinelles 0.0/0.0 si la localisation est indisponible.
- Le canal de notification est initialise au demarrage applicatif.

## Documentation complementaire

- Enonce du mini-projet: docs/GuardianTrack_Enonce_extracted.txt
- Reponses techniques: docs/Reponses_Questions_Techniques.md
- Instructions agent: AGENTS.md
