# ShellGame

Jeu de suivi visuel en Java natif pour Android. Repère la pièce, suis les échanges puis touche le verre qui la cache. Chaque profil conserve son niveau et son historique sur l’appareil.

## Démarrer dans Android Studio

1. Ouvrir le dossier contenant settings.gradle.kts et laisser Gradle synchroniser le module app.
2. Utiliser le JDK fourni par Android Studio, installer la plateforme Android SDK 37 et les outils de compilation proposés par le gestionnaire de SDK. Les sources Java ciblent Java 11.
3. Choisir un téléphone ou un émulateur API 24 ou supérieure. Pour les tests de jeu, laisser les animations activées à la vitesse normale.
4. Lancer la configuration app. Créer un joueur, le sélectionner puis toucher **Jouer**. Chaque niveau accorde un essai. Une victoire débloque le suivant, jusqu’au cinquième. Quitter en cours de jeu enregistre un abandon. **Historique** affiche les parties du profil sélectionné.

## Compiler et tester

Depuis la racine, dans PowerShell sous Windows :

~~~powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat lintDebug
~~~

Sous Linux ou macOS, utiliser ./gradlew. Pour les tests instrumentés, démarrer un émulateur de test dédié ou connecter un appareil de test. Les tests créent des joueurs et modifient la base de la variante debug. Utiliser un environnement de test distinct de ses données personnelles.

- APK de développement : app/build/outputs/apk/debug/app-debug.apk
- Tests JVM : app/build/reports/tests/testDebugUnitTest/index.html
- Tests Android : app/build/reports/androidTests/connected/debug/index.html
- Lint : app/build/reports/lint-results-debug.html

## Étudier le projet

- [Diagramme de classes validé](docs/diagramme-uml.webp) et [exigences](docs/requirements.md)
- [Architecture et chemin d’un clic](docs/architecture.md)
- [MLD, MPD et transactions](docs/database.md)
- [Journal de développement](docs/development-log.md)
- [Sources Java](app/src/main/java/com/example/shellgame) et [layouts XML](app/src/main/res/layout)

Pour une démonstration rapide, commencer au niveau 1. Avec deux verres, chaque échange inverse les positions. Après trois échanges, la cible se trouve du côté opposé. Vérifier ensuite le niveau du joueur et le niveau de la partie passée dans l’historique.
