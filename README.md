# Application-Android-Sante-IMC
Application Android de gestion et de suivi de la santé qui calcul IMC avec Java et SQLite.


## Comptes et données
Chaque personne crée un compte (nom, e-mail, mot de passe). Les comptes et les mesures
sont enregistrés dans une base SQLite sur le téléphone ; les mots de passe sont stockés
sous forme d'empreinte salée. Il n'y a pas de serveur : un compte n'existe que sur
l'appareil où il a été créé.

## Lancer
`./gradlew installDebug`, avec un appareil ou un émulateur connecté (`adb devices`).
