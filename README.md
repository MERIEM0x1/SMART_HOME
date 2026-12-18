# Smart Home – Application Android de contrôle domotique

Application Android (Java) qui permet de piloter et de surveiller une maison connectée à partir d'un smartphone. Les appareils (microcontrôleurs type ESP32/ESP8266) sont reliés au cloud **Blynk** ; l'application les commande et lit leur état via l'API HTTP de Blynk.

## Fonctionnalités

| Écran | Description |
|---|---|
| **Connexion** | Authentification par e-mail / mot de passe (comptes stockés en local dans SQLite) |
| **Accueil** | Page d'accueil de l'application |
| **Lumières** | Commande de LED / lampes ; l'utilisateur peut ajouter ses propres contrôles (nom + broche virtuelle) |
| **Porte** | Ouverture / fermeture, avec bouton d'actualisation de l'état |
| **Climatisation** | Marche/arrêt, température, mode, ventilation, oscillation, affichage |
| **Télévision** | Marche/arrêt, volume, chaîne |
| **Imprimante** | Choix d'une image et envoi d'une commande d'impression |
| **Température** | Courbe de température en temps réel (MPAndroidChart) |
| **Alarme** | Détection d'alarme (incendie) via Blynk, notification, sonnerie et envoi de SMS |
| **Ajout d'utilisateur** | Réservé à l'administrateur : création de comptes |

## Technologies

- Java 11, Android SDK (minSdk 24, targetSdk 35), Gradle (Kotlin DSL)
- Volley et OkHttp pour les appels HTTP vers Blynk
- SQLite (`DatabaseHelper`) pour les utilisateurs et les contrôles LED
- MPAndroidChart pour les graphiques
- Material Components, View Binding

## Structure du projet

```
app/src/main/java/com/example/smarthome/
├── LoginActivity.java        # connexion
├── MainActivity.java         # navigation entre les écrans
├── DatabaseHelper.java       # base SQLite (utilisateurs, LED)
├── HomeFragment.java
├── LightFragment.java
├── DoorFragment.java
├── ClimFragment.java
├── TvFragment.java
├── PrinterFragment.java / PrintFragment.java
├── TempFragment.java
├── AlarmeFragment.java
└── AjoutUtilisateurFragment.java
app/src/main/res/             # layouts, icônes, son d'alarme
```

## Installation et exécution

1. Installer **Android Studio** (version récente) avec un SDK Android 35.
2. Cloner le dépôt :
   ```
   git clone https://github.com/VOTRE_UTILISATEUR/smarthome.git
   ```
3. Ouvrir le dossier dans Android Studio et laisser Gradle synchroniser les dépendances.
4. Configurer vos propres jetons Blynk (voir ci-dessous).
5. Lancer l'application sur un émulateur ou un téléphone (Exécuter ▶).

## Configuration de Blynk

Chaque écran utilise un jeton d'authentification Blynk (`authToken` / `BLYNK_TOKEN`) défini en haut de son fichier Java (`AlarmeFragment`, `ClimFragment`, `DoorFragment`, `LightFragment`, `PrintFragment`, `TvFragment`, `TempFragment`). Remplacez-les par les jetons de vos propres appareils Blynk, ainsi que le numéro de téléphone de destination des SMS dans `AlarmeFragment`.

> Ne publiez jamais de vrais jetons Blynk dans un dépôt public : toute personne qui les voit peut commander vos appareils.

## Permissions demandées

`INTERNET`, `CAMERA`, `POST_NOTIFICATIONS`, `SEND_SMS`, `VIBRATE`.

## Compte administrateur

Un compte administrateur est défini dans `LoginActivity` ; il permet d'ajouter d'autres utilisateurs. Changez ses identifiants avant tout usage réel.

## Auteurs

Projet réalisé par : _à compléter_
