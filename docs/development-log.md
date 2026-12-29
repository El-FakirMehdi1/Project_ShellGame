# Journal pédagogique de ShellGame

## Phase 1 — Lire les sources

Le diagramme définit six entités. Le document des exigences précise le déroulement P1–P7 et le barème. Les validations ultérieures confirment les types, les cinq niveaux et les interruptions, malgré les mentions « à valider » restées dans le document initial. Le skill impose les packages et la répartition des responsabilités.

Deux choix de traduction méritent une explication à l’oral :

- Le numéro d’un verre ne code pas sa position. La liste ordonnée et les permutations restituent les positions. Cela évite de modifier les deux verres en base à chaque déplacement.
- Le rôle verre_piece est inclus dans la composition. La pièce est un dessin dans la vue, la cible est une référence dans Partie. Aucune septième entité n’est nécessaire.

## Phase 2 — Conserver le modèle existant

Joueur et Niveau ont chacun une collection de parties. Partie constitue ses Verre et vérifie la cible. Rotation associe deux verres distincts, Tentative un seul. Les contrôles d’unicité parcourent la partie entière. StatutPartie encode les quatre états. Les six tests ModeleTest et les tests d’exemple restent présents.

## Phase 3 — Définir le contrat des DAO

JoueurDao crée, recherche, liste et actualise les profils. NiveauDao fournit les configurations triées. PartieDao insère, clôture, récupère les interruptions et lit l’historique. VerreDao, RotationDao et TentativeDao insèrent puis reconstruisent les éléments associés. TransactionDao expose une opération atomique. Cette phase a été compilée et vérifiée avec les tests JVM existants.

## Phase 4 — Persister le graphe

ShellGameDatabaseHelper initialise le schéma. BaseDao partage l’accès technique. SQLiteJoueurDao, SQLiteNiveauDao, SQLitePartieDao, SQLiteVerreDao, SQLiteRotationDao, SQLiteTentativeDao et SQLiteTransactionDao implémentent les contrats. La position se recalcule à partir des échanges. Le diagramme nomme l’ordre « order », traduit en ordre pour éviter le mot SQL réservé. Le minimum de verres est garanti par la construction du graphe puis son insertion atomique. Voir [database.md](database.md).

## Phase 5 — Centraliser les décisions

ShellGameService et ShellGameServiceImpl appliquent P1–P7. Le premier indice est tiré uniformément. Le deuxième est tiré parmi les autres indices pour éviter un échange sans déplacement. Le test de la cible précède le contrôle du quota. ReglesTest vérifie ce point avec deux essais, alors que les lignes initiales donnent un essai chacune. Le numéro du niveau joué appartient à la partie et le niveau courant au profil.

## Phase 6 — Injecter les implémentations

AppContainer construit les DAO autour du même helper. ShellGameApplication initialise l’unique service et sérialise les opérations sur un exécuteur. ServiceTest vérifie ce câblage avec SQLite sur Android. La phase a été testée avant l’ajout des écrans.

## Phase 7 — Construire les écrans

AccueilActivity et AccueilAction gèrent sélection, création et progression. JeuActivity pilote la mémorisation et les échanges. JeuAction anime les verres et transmet les clics. HistoriqueActivity et HistoriqueAction rendent les résultats du joueur. Controleur et Ecran mutualisent les opérations communes à leurs rôles respectifs.

Layouts : activity_accueil.xml, activity_jeu.xml, activity_historique.xml, item_verre.xml, item_niveau.xml et item_partie.xml. Les illustrations de la pièce et des verres sont des dessins vectoriels XML. Le manifeste déclare la classe Application et les trois contrôleurs. La création de profil ferme le clavier pour laisser les commandes accessibles.

## Phase 8 — Vérifier les résultats

Environnement de vérification : émulateur Pixel 7, Android 17, API 37. Variante debug.

| Suite | Tests réussis | Contrôles |
| --- | ---: | --- |
| ModeleTest | 6 | Composition, liens inverses, numérotation, cible, dates |
| ReglesTest | 3 | Dernier essai, répétition du choix, singleton et blocage |
| ExampleUnitTest | 1 | Test initial du projet |
| SQLiteTest | 3 | Transactions, contraintes composites, cascade, relecture et unicité |
| ServiceTest | 1 | Cinq niveaux, victoire au plafond, défaite, abandon, récupération |
| InterfaceTest | 3 | Création, historique vide, recréation pendant le mélange, sélection et sortie |
| ExampleInstrumentedTest | 1 | Identité du package |

Les premiers essais Espresso ont mis en évidence deux hypothèses fragiles : l’absence de profils existants et la disponibilité permanente du premier message. Les tests ouvrent le formulaire selon l’état réel et attendent la phase de mélange avant la recréation. La dernière exécution combinée a réussi avec 10 tests JVM et 8 tests Android, aucun échec ni test ignoré. Lint a relevé 0 erreur et 6 avertissements de ressources inutilisées du thème initial.

Vérifications manuelles sur l’émulateur : victoire au niveau 1 après trois permutations et passage au niveau 2. Sur une autre session, arrêt forcé pendant le jeu puis relance à froid. L’historique du joueur a affiché un abandon avec un échange et zéro tentative.

## Phase 9 — Préparer la soutenance

Le [README](../README.md) donne les commandes de démarrage. [Architecture](architecture.md) suit le parcours d’un choix utilisateur. [Base de données](database.md) explique les clés composées et la transaction de création.

Limites à présenter : historique chargé intégralement pour chaque profil, configuration des niveaux fixe en version 1 et tests instrumentés sur une seule configuration d’émulateur. La conservation de la session à la recréation utilise les méthodes AndroidX de rétention personnalisée signalées comme obsolètes par le compilateur.
