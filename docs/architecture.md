# Architecture de ShellGame

Références : [skill du professeur](../.agents/skills/android-layered-architecture/SKILL.md), [UML](diagramme-uml.webp) et [règles](requirements.md).

## Du clic à la sauvegarde

~~~text
XML → JeuAction → JeuActivity → ShellGameService
                                 ↓
                         ShellGameServiceImpl
                                 ↓
                     interfaces DAO + TransactionDao
                                 ↓
                       DAO SQLite → SQLiteDatabase
~~~

1. JeuAction associe à chaque position le Verre qui l’occupe au moment du choix. Son interface Listener transmet cet objet au contrôleur.
2. JeuActivity appelle choisir sur le service obtenu auprès de ShellGameApplication. Le contrôleur gère les délais, la navigation et les interruptions.
3. Le service vérifie le mélange et l’appartenance du verre. Il crée une Tentative, vérifie la cible avant le quota et décide de la progression.
4. Les DAO enregistrent ces changements dans la même transaction. L’Activity reçoit ensuite le résultat sur le thread graphique et demande à l’Action de révéler la pièce.

## Responsabilités et patrons

- **model** — Joueur, Niveau, Partie, Verre, Rotation et Tentative sont des Java Beans indépendants d’Android. StatutPartie borne les états. Les listes en lecture seule protègent les liens inverses. Le rôle verrePiece référence un objet de la composition.
- **persistence.dao** — Le Bridge découple les cas d’usage des DAO concrets. Six interfaces décrivent les opérations utiles aux entités. TransactionDao permet de regrouper plusieurs écritures sans exposer SQLite au métier.
- **persistence.sqlite et persistence.database** — Les DAO ouvrent leurs curseurs avec try-with-resources et construisent les Beans. Le helper crée le schéma et les niveaux. Voir le [modèle relationnel](database.md).
- **business** — ShellGameService expose les cas d’usage. ShellGameServiceImpl utilise un constructeur privé et une classe interne Holder pour initialiser le Singleton à la première demande de façon sûre. L’application sérialise les opérations sur un seul fil de travail. Le singleton ne construit aucun DAO.
- **application** — AppContainer partage un helper entre les DAO. ShellGameApplication.onCreate injecte les dépendances dans le service puis programme le traitement des parties interrompues avant les demandes des écrans.
- **presentation.activity** — AccueilActivity, JeuActivity et HistoriqueActivity sont les contrôleurs MVC. Controleur centralise l’accès à l’application et ignore les retours asynchrones destinés à un écran arrêté.
- **presentation.action** — AccueilAction, JeuAction et HistoriqueAction reçoivent leur Activity. Avec Ecran, elles chargent le XML, lisent les champs, présentent les objets et signalent les actions via Listener. Le profil sélectionné voyage entre écrans par son identifiant. Les associations du modèle restent des objets.

## Échanges et cycle de vie

La liste des verres représente les positions. Chaque Rotation figure sur deux verres. Compter les liens puis diviser par deux donne le nombre d’échanges. L’Activity mémorise les deux indices avant permutation. L’Action anime deux arcs opposés et signale la fin. La rotation suivante attend ce signal.

La session retenue lors d’une recréation de configuration ne contient aucune vue. Les callbacks et animations de l’ancien écran sont annulés. Une permutation déjà enregistrée peut être réaffichée sans nouvelle insertion. Une sortie réelle déclenche l’abandon sur la même file que les écritures précédentes. Le processus suivant récupère les sessions restées ouvertes après un arrêt brutal.
