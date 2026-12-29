# ShellGame — Exigences et conception

Phase 1. Source du modèle : [diagramme UML, version 2 validée](diagramme-uml.webp).
Les règles P1 à P7, les cinq niveaux et l’abandon en cas d’interruption sont validés. Les types Java restent à valider.

## 1. Modèle confirmé par le diagramme

Les attributs sont privés. Le diagramme ne précise ni leurs types ni les clés SQLite.

| Entité | Attributs UML | Rôle |
| --- | --- | --- |
| Joueur | id, nom, niveau_actuel | Identifie le joueur et conserve son niveau actuel. |
| Partie | id, status, date_debut | Situe une session dans le temps et porte son état. |
| Niveau | niveau, nbr_verre, speed, nbr_rotation, nbr_tentative | Regroupe les paramètres de difficulté. |
| Verre | num | Représente un verre de la partie. |
| Rotation | order | Situe une rotation dans la séquence de la partie. |
| Tentative | id, numero, date | Identifie et date un choix de verre. |

### Associations et invariants

| Lien | Contraintes dans les deux sens |
| --- | --- |
| Joueur — Partie | Un joueur a 0 à plusieurs parties. Chaque partie a exactement un joueur. |
| Niveau — Partie | Un niveau concerne 0 à plusieurs parties. Chaque partie a exactement un niveau. |
| Partie ◆— Verre | Composition ordonnée de 2 à 5 verres. Chaque verre appartient exclusivement à une partie et dépend de son cycle de vie. |
| Partie — verre_piece | Chaque partie désigne exactement un verre parmi ses propres verres (subset). Un verre est cible de 0 ou 1 partie. |
| Verre — Rotation | Chaque rotation implique exactement deux verres de la même partie. Un verre participe à 0 à plusieurs rotations. La valeur de order est unique dans cette partie. |
| Verre — Tentative | Chaque tentative désigne exactement un verre. Un verre peut être choisi 0 à plusieurs fois. La valeur de numero est unique dans la partie, tous verres confondus. |

La partie d’une tentative se déduit du verre choisi, celle d’une rotation des deux verres. Seul le lien Partie–Verre porte un losange de composition. La pièce est représentée par le rôle verre_piece. Le diagramme distingue niveau_actuel du joueur et niveau associé à une partie.

Exemples de contrôle : refuser un sixième verre, une cible extérieure, une rotation entre deux parties ou deux tentatives de même numéro sur deux verres d’une partie. Deux parties différentes peuvent réutiliser le même numéro de tentative ou ordre de rotation.

## 2. Règles métier validées

| Réf. | Règle | Critère de validation |
| --- | --- | --- |
| P1 | Créer ou sélectionner un joueur et démarrer à son niveau actuel. Un nouveau joueur commence au premier niveau configuré. | La partie conserve le niveau joué même après progression. |
| P2 | Créer exactement nbr_verre verres, numérotés de 1 à nbr_verre. Tirer uniformément le verre cible, montrer la pièce puis la cacher. | Le numéro identifie le verre dans la partie et reste stable pendant les déplacements. |
| P3 | Effectuer nbr_rotation échanges successifs de deux verres distincts, dans l’ordre croissant à partir de 1. Interpréter speed comme la durée en millisecondes d’un échange. | Les positions changent, la pièce suit son verre. Les choix sont bloqués pendant le mélange. |
| P4 | Après le mélange, enregistrer chaque sélection avec sa date et son numéro à partir de 1. Autoriser un nouveau choix du même verre sans remélanger. | Chaque sélection valide consomme une tentative. |
| P5 | Une partie EN_COURS se termine par GAGNEE, PERDUE ou ABANDONNEE. Tester la réussite avant l’épuisement du quota nbr_tentative. | Un bon choix au dernier essai gagne. Un dernier échec perd. Révéler la cible après victoire ou défaite et bloquer les choix en fin de partie. |
| P6 | Après victoire, passer au niveau suivant s’il existe. Au dernier niveau ou après défaite, conserver le niveau. | Rejouer crée une nouvelle partie et réinitialise les compteurs. |
| P7 | Sauvegarder localement la partie, ses échanges et ses essais. Afficher l’historique par joueur, du plus récent au plus ancien. | Après réouverture, les résultats terminés, y compris les abandons, sont consultables. |

### Interruption

Une partie interrompue passe de EN_COURS à ABANDONNEE, sans reprise ni changement de niveau. Rejouer lance une nouvelle partie.

Interprétation Android proposée : quitter le jeu ou envoyer l’application en arrière-plan interrompt la partie. Une simple recréation de l’écran lors d’un changement d’orientation conserve la session. Au démarrage à froid, clôturer comme abandonnée toute partie restée EN_COURS après un arrêt brutal.

### Configuration initiale des cinq niveaux

Valeurs choisies pour la première version. Plus la durée speed diminue, plus les verres se déplacent vite.

| niveau | nbr_verre | speed (ms par échange) | nbr_rotation | nbr_tentative |
| ---: | ---: | ---: | ---: | ---: |
| 1 | 2 | 1000 | 3 | 1 |
| 2 | 3 | 850 | 5 | 1 |
| 3 | 4 | 700 | 7 | 1 |
| 4 | 5 | 550 | 9 | 1 |
| 5 | 5 | 400 | 12 | 1 |

Avec deux verres et deux essais, choisir chaque verre garantirait la victoire. Un essai par niveau maintient l’enjeu dès le début. P4 et P5 restent applicables à un niveau configuré avec plusieurs essais. Une victoire au niveau 5 conserve le niveau 5. Prévoir le chargement de ces paramètres depuis SQLite via le service.

### Types Java proposés — à valider

| Entité | Attributs et types |
| --- | --- |
| Joueur | id : Long, nom : String, niveau_actuel : int |
| Partie | id : Long, status : StatutPartie, date_debut : java.util.Date |
| Niveau | niveau, nbr_verre, speed, nbr_rotation, nbr_tentative : int |
| Verre | num : int |
| Rotation | order : int |
| Tentative | id : Long, numero : int, date : java.util.Date |

Long accepte une valeur absente avant insertion SQLite. Les entiers représentent les compteurs, les numéros et la durée en millisecondes. StatutPartie est une énumération proposée dans model/StatutPartie.java pour les quatre états. Les dates représentent des instants stockés en millisecondes depuis l’époque Unix, compatibles avec le minimum Android API 24. Prévoir des copies défensives de Date dans les Beans.

Conserver les associations sous forme de références objet et de collections. En particulier, Partie référence un Niveau et un Verre cible, et contient une liste ordonnée de Verre. Le niveau_actuel du joueur est le numéro du niveau courant.

## 3. Architecture imposée et traduction proposée

Android natif Java 11, namespace com.example.shellgame, vues XML. Appliquer le [skill du projet](../.agents/skills/android-layered-architecture/SKILL.md) à chaque phase.

- Modèle : six Java Beans indépendants d’Android, champs privés, constructeur vide et constructeurs utiles, accesseurs publics. Références objet et collections bidirectionnelles synchronisées. Vérifier les contraintes à la constitution d’une partie complète et après modification. Conserver l’ordre des verres dans une liste.
- Persistance : six interfaces DAO et six implémentations SQLite. Utiliser SQLiteOpenHelper et SQLiteDatabase. Mapper les objets et préserver les liens au chargement. Proposition : conserver la position séparément de num, utiliser une clé de partie technique pour les unicités composites et vérifier la cohérence des verres par clés étrangères et transactions. Mapper order sur une colonne telle que ordre_rotation.
- Métier : ShellGameService expose les cas d’usage validés. ShellGameServiceImpl est un singleton à constructeur privé et création différée sûre en concurrence. Il reçoit les interfaces DAO par injection.
- Application : AppContainer construit la base et les DAO. Seul ShellGameApplication.onCreate() initialise le singleton et conserve le service accessible aux contrôleurs.
- MVC : les Activities coordonnent le service, la navigation et le cycle de jeu. Les Actions lient les XML, formatent les valeurs, lisent les saisies et transmettent les événements via des interfaces internes sans références de méthode. Les données dynamiques proviennent du modèle via le service.

## 4. Arborescence Java proposée

Sous app/src/main/java/com/example/shellgame/ :

~~~text
model/
  Joueur.java
  Partie.java
  Niveau.java
  Verre.java
  Rotation.java
  Tentative.java
persistence/
  dao/
    JoueurDao.java
    PartieDao.java
    NiveauDao.java
    VerreDao.java
    RotationDao.java
    TentativeDao.java
  sqlite/
    SQLiteJoueurDao.java
    SQLitePartieDao.java
    SQLiteNiveauDao.java
    SQLiteVerreDao.java
    SQLiteRotationDao.java
    SQLiteTentativeDao.java
  database/
    ShellGameDatabaseHelper.java
business/
  ShellGameService.java
  ShellGameServiceImpl.java
application/
  AppContainer.java
  ShellGameApplication.java
presentation/
  action/
    AccueilAction.java
    JeuAction.java
    HistoriqueAction.java
  activity/
    AccueilActivity.java
    JeuActivity.java
    HistoriqueActivity.java
~~~

Écrans proposés : sélection du joueur et lancement à l’accueil, mélange et résultat dans le jeu, consultation des parties dans l’historique. Sous app/src/main/res/layout/ prévoir activity_accueil.xml, activity_jeu.xml et activity_historique.xml ainsi que item_verre.xml et item_partie.xml pour les éléments répétés.

## 5. Plan de développement

1. Valider les exigences, les types, les paramètres des niveaux et les écrans.
2. Construire les Beans et tester les liens inverses, les bornes et les contraintes par partie.
3. Définir les DAO puis implémenter SQLite. Vérifier les sauvegardes et relectures avec ordre et cible conservés.
4. Définir le service puis son singleton. Tester les scénarios retenus, dont la dernière tentative.
5. Construire AppContainer puis initialiser le service dans Application.onCreate() et déclarer l’application dans le manifeste.
6. Réaliser les Actions, puis les Activities et les layouts XML. Vérifier les interactions et la navigation.
7. Compiler, exécuter les tests Java et Android, jouer une partie complète et contrôler la persistance après redémarrage.
