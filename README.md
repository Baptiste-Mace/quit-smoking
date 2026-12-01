# Quit smoking 🌱

Application Android **gratuite, sans publicité et 100 % hors ligne** pour arrêter de fumer.
Aucun compte, aucun pistage, aucune permission Internet : toutes les données restent sur le téléphone (DataStore).

## Fonctionnalités

- **Onboarding** : cigarettes fumées par jour, prix du paquet, cigarettes par paquet (20 par défaut), date et heure d'arrêt, choix et nom de ton compagnon.
- **Accueil** : compteur en direct « Libre depuis X j X h X min », argent économisé, cigarettes évitées, temps de vie gagné, CO₂ et eau préservés.
- **Compagnon** : 6 animaux au choix (chat, chien, panda, poisson, triton, poule) qui évoluent en 15 stades : 0, 24 h, 72 h, 1 sem., 2 sem., 1 mois, 2 mois, 3 mois, 6 mois, 9 mois, 1 an, 2 ans, 5 ans, 10 ans, 15 ans — avec barre de progression, nom du prochain stade et grille d'évolution (stades à venir grisés). Chaque animal a ses propres illustrations, qui grandissent à chaque stade (62 % au stade 1, 100 % au stade 15) : le chat (du chat enfumé à l'esprit de la forêt), le chien (du chiot enfumé à l'esprit étoilé), le panda (du panda enfumé au sage céleste), le poisson (du poisson enfumé au dragon céleste), le triton (du triton enfumé à l'esprit irisé) et la poule (de l'œuf enfumé au phénix céleste). Les images `pet_<animal>_01.webp` … `pet_<animal>_15.webp` (512×512, fond transparent) sont dans `app/src/main/res/drawable-nodpi/`, déclarées dans `ui/pets/PetImages.kt` (noms de stades dans `PetStageNames`).
- **Ma cagnotte** : l'argent économisé défile en direct, avec 6 paliers et ce qu'ils permettraient de s'offrir (100 € un bon resto, 500 € un vélo, 1 000 € un smartphone, 5 000 € un voyage au Japon, 10 000 € une voiture d'occasion, 50 000 € un apport pour une maison). La carte de l'accueil montre le prochain palier ; touchée, elle ouvre l'écran « Ma cagnotte » avec la date (atteinte ou estimée) de chaque palier. Chaque nouveau palier est fêté une fois.
- **Bienfaits** : frise chronologique (20 min → 15 ans) avec étapes atteintes / à venir et progression.
- **« J'ai craqué »** : remet le compteur à zéro (après confirmation).
- **Phrase au démarrage** : à chaque ouverture, un écran plein écran affiche une phrase positive (style PNL / auto-hypnose) avec un exercice de respiration guidée (« Inspire… expire… »). Tirage aléatoire sans répétition des 10 dernières phrases ; désactivable dans Réglages. Le bouton « 🌿 J'ai besoin d'une phrase » de l'accueil en affiche une à tout moment.
- **Réglages** : modification de toutes les informations, phrase au démarrage, effacement des données.

## Calculs et sources

| Indicateur | Formule | Source |
| --- | --- | --- |
| Cigarettes évitées | jours écoulés × cigarettes/jour | — |
| Argent économisé | cigarettes évitées × prix du paquet ÷ cigarettes/paquet | — |
| Vie gagnée | ≈ 20 min par cigarette évitée | Jackson et al., *Addiction*, UCL 2024 |
| CO₂ évité | ≈ 14 g CO₂e par cigarette | OMS, *Tobacco: poisoning our planet*, 2022 |
| Eau préservée | ≈ 3,7 L par cigarette | OMS, *Tobacco: poisoning our planet*, 2022 |
| Bienfaits | 20 min, 8 h, 24 h, 48 h, 72 h, 2 sem., 1 mois, 3 mois, 1 an, 5, 10, 15 ans | OMS, Tabac Info Service |

Conventions : 1 mois = 30 jours, 1 an = 365 jours. Valeurs indicatives, elles ne remplacent pas un avis médical.
Besoin d'aide ? **Tabac Info Service : 39 89**.

## Phrases de motivation

Les ~60 phrases (`app/src/main/res/values/motivation.xml`) sont des **textes originaux** écrits pour cette application,
*inspirés de l'approche d'Allen Carr* (rien à sacrifier, pas besoin de volonté, le manque comme dernier sursaut du piège,
la joie d'être non-fumeur). Elles ne citent pas son livre et le projet n'a **aucune affiliation** avec Allen Carr ou Allen Carr's Easyway.

## Stack

Kotlin, Jetpack Compose (Material 3), DataStore Preferences. `minSdk 26`, `targetSdk 34`.

## Compiler et tester

Prérequis : JDK 17 et le SDK Android (ou Android Studio, qui fournit les deux).

```bash
# SDK : définir ANDROID_HOME ou créer local.properties avec sdk.dir=/chemin/vers/Android/sdk
./gradlew testDebugUnitTest   # tests unitaires (calculs, stades, bienfaits, phrases)
./gradlew assembleDebug       # APK : app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug        # installation sur un appareil/émulateur connecté
```

Au premier lancement, `./gradlew` télécharge `gradle-wrapper.jar` (Gradle 8.9) et vérifie sa somme SHA-256 officielle.
La CI GitHub Actions (`.github/workflows/android.yml`) lance tests, lint et build à chaque push et publie l'APK de debug.

## Licence

Code source disponible, usage non commercial uniquement ([PolyForm Noncommercial 1.0.0](LICENSE)). Les versions 1.0.0 et 1.1.0 restent sous licence MIT.
