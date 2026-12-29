# SQLite — ShellGame

Source : [diagramme validé](diagramme-uml.webp). La base privée shellgame.db, version 1, est ouverte par [ShellGameDatabaseHelper](../app/src/main/java/com/example/shellgame/persistence/database/ShellGameDatabaseHelper.java).

## Modèle logique de données (MLD)

Les clés primaires sont en gras. Une flèche indique une référence.

| Relation | Attributs |
| --- | --- |
| niveau | **niveau**, nbr_verre, speed, nbr_rotation, nbr_tentative |
| joueur | **id**, nom, niveau_actuel → niveau |
| partie | **id**, joueur → joueur.id, niveau → niveau, date_debut, status, verre_piece |
| verre | **partie** → partie.id, **num** |
| rotation | **partie**, **ordre**, a, b |
| tentative | **id**, partie, numero, date, choix |

Les couples (id, verre_piece) de partie, (partie, a) et (partie, b) de rotation et (partie, choix) de tentative référencent tous verre(partie, num). Ainsi, même si deux parties ont chacune un verre 1, aucune association ne traverse la frontière entre elles.

## Modèle physique de données (MPD)

Toutes les colonnes sont obligatoires. Les identifiants simples sont des INTEGER PRIMARY KEY. Les dates sont des INTEGER en millisecondes depuis le 1er janvier 1970 UTC. Le nom et le statut sont des TEXT. Les autres valeurs sont des INTEGER.

| Table | Contraintes de stockage et d’écriture |
| --- | --- |
| niveau | Numéro de 1 à 5, 2 à 5 verres, durée positive en ms, rotations ≥ 0 et tentatives ≥ 1. Les cinq lignes de P1–P7 sont insérées à la création. |
| joueur | Nom non vide après trim. Le niveau courant doit exister. Les homonymes sont distingués par leur id. |
| partie | États EN_COURS, GAGNEE, PERDUE, ABANDONNEE. Index historique(joueur, date_debut DESC, id DESC) pour départager les dates identiques. |
| verre | PK(partie,num), num de 1 à 5. Le déclencheur borne empêche de dépasser la taille du niveau à l’insertion. |
| rotation | PK(partie,ordre), ordre positif et a différent de b. La colonne ordre évite le mot SQL réservé ORDER. |
| tentative | UNIQUE(partie,numero), numero positif. Plusieurs choix du même verre sont possibles. |

## Écritures et relecture

1. Le helper active les clés étrangères à chaque ouverture. La partie référence son verre cible avant la création des verres. Cette clé est différée jusqu’à la validation de la transaction. Le modèle crée exactement le nombre de verres du niveau et le service insère toute la composition dans cette transaction. La borne inférieure du nombre de lignes repose sur ce chemin d’écriture. Une insertion SQL manuelle incomplète avec une cible existante peut contourner cette borne.
2. La suppression de la partie entraîne celle des verres puis des rotations et tentatives par cascade. Les DAO applicatifs conservent l’historique.
3. Chaque échange sauvegarde les deux identités stables. Pour restituer l’ordre, le DAO recharge les verres par num puis rejoue les permutations par ordre croissant. Exemple : [1, 2, 3] devient [3, 2, 1] après échange de 1 et 3. Si la cible est le verre 1, elle se trouve désormais en troisième position.
4. L’écriture de la tentative, du résultat et de la progression est atomique. La clôture vérifie que le statut était EN_COURS. Un redémarrage à froid transforme les parties encore ouvertes en abandons.
5. Les paramètres des niveaux sont fixes en version 1. Le schéma conserve le niveau joué, sans copier sa configuration. Une future modification des paramètres nécessiterait de versionner les niveaux pour relire les anciennes parties fidèlement.
