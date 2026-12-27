# Application-Android-Sante-IMC
Application Android de gestion et de suivi de la santé qui calcul IMC avec Java et SQLite.


## Comptes et données
- Inscription par e-mail avec lien de confirmation, ou connexion avec Google (Firebase Authentication).
- « Mot de passe oublié ? » envoie un lien pour en choisir un nouveau.
- Mode invité : le calcul fonctionne sans compte et rien n'est enregistré.
- Les mesures et le profil restent sur le téléphone (SQLite) : ils ne suivent pas le compte
  d'un appareil à l'autre.

## Lancer
`./gradlew installDebug`, avec un appareil ou un émulateur connecté (`adb devices`).

Google exige une clé de signature connue de Firebase : sur un autre ordinateur, ajoutez
son empreinte SHA-1 (`./gradlew signingReport`) dans les paramètres du projet Firebase.

## Partager
`./gradlew assembleDebug` crée `app/build/outputs/apk/debug/app-debug.apk`, à envoyer
directement aux personnes qui veulent installer l'application.
