# Quoridor en Java

Une adaptation du jeu de société Quoridor en Java, avec une interface graphique Swing. Tous les joueurs jouent à tour de rôle sur le même ordinateur, dans l'un des deux modes :

- **Classique**, à 2 ou 4 joueurs : traversez le plateau avant les autres, en posant des murs pour les ralentir.
- **Pac-Man** : Pac-Man doit manger les 4 pac-gommes avant que les 4 fantômes ne lui prennent ses 3 vies.

Projet réalisé dans le cadre du BUT informatique.

| Mode classique | Mode Pac-Man |
| --- | --- |
| ![Partie classique à 2 joueurs, avec des murs posés et les cases accessibles en vert](img/capture_classique.png) | ![Début d'une partie Pac-Man : Pac-Man au centre, un fantôme par côté et 4 pac-gommes](img/capture_pacman.png) |

## Lancer le jeu

Il faut un **JDK 21 ou plus récent**, sans aucune autre bibliothèque. Sous Linux ou macOS :

```bash
git clone https://github.com/EnolaK64/java-quoridor.git
cd java-quoridor
javac -d out $(find Game/src -name "*.java")
java -cp out Main
```

Avec IntelliJ IDEA, ouvrez le dossier du dépôt, choisissez un SDK 21 ou plus récent, puis lancez `Game/src/Main.java`.

## Comment jouer

L'écran de configuration permet de choisir la partie :

| Réglage | Choix |
| --- | --- |
| Mode de jeu | `NORMAL` (classique) ou `PACMAN` |
| Taille du plateau | `SMALL` (9×9) ou `BIG` (11×11) |
| Nombre de joueurs (mode classique) | 2 ou 4 |
| Murs par joueur (mode classique) | 8, 10 ou 12 à 2 joueurs ; toujours 5 à 4 joueurs |
| Placement des murs (mode Pac-Man) | `FIXED_PLACING` (toujours les mêmes) ou `RANDOM_PLACING` (au hasard) |

Pendant la partie, les cases accessibles sont en vert : cliquez sur l'une d'elles pour déplacer le pion. Le panneau de droite indique à qui est le tour. À la fin, vous pouvez rejouer avec les mêmes réglages ou revenir au menu.

### Mode classique

Chaque pion part du milieu d'un côté du plateau. Le premier à atteindre le côté opposé gagne.

À votre tour, déplacez votre pion d'une case **ou** posez un mur, long de deux cases. Pour poser un mur, cliquez entre deux cases : son emplacement s'affiche en gris au survol s'il est autorisé. Un mur ne peut ni chevaucher ni croiser un autre mur, ni priver un joueur de tout chemin vers son côté d'arrivée.

### Mode Pac-Man

Six murs sont posés au départ, et les joueurs n'en ajoutent pas. Pac-Man part du centre et joue en premier, puis vient le tour de chaque fantôme. Les déplacements se font case par case, un clic à la fois.

- **Pac-Man** avance de 2 cases. S'il mange une pac-gomme, il repart pour 3 cases, pendant lesquelles il peut manger les fantômes.
- **Un fantôme** avance d'une case, ou de 2 s'il voit Pac-Man en ligne droite, sans mur entre eux, au début de son tour. Il ne peut pas passer sur une pac-gomme.
- **Si un fantôme attrape Pac-Man**, celui-ci perd une vie. Tous les pions reviennent à leur place, y compris les fantômes mangés, mais pas les pac-gommes déjà mangées.

## Architecture

Le code suit le modèle **MVC** : `model` contient les règles, `view` l'interface Swing, et `controller` transmet les actions du joueur au modèle.

- **Observer** : le modèle prévient la vue à chaque tour et à chaque changement d'écran, sans dépendre d'elle (`TurnObserver`, `GameObserver`).
- **Strategy** : le placement des murs du mode Pac-Man, fixe ou aléatoire (`WallPlacingStrategy`).
- **Méthode patron** : le panneau d'informations, dont chaque mode définit le contenu (`GameStatsPanel`).
- **Double dispatch** : les rencontres entre Pac-Man et les fantômes se règlent entre les pions, sans que `Game` teste leur type (`PlayerModel` et ses sous-classes).

Pour aller plus loin, le [rapport](rapport.md) explique les choix de conception et l'interprétation des règles, et le [diagramme de classes](diagram.puml) est au format PlantUML.

## Ce qui n'est pas fait

- Jouer contre l'ordinateur.
- Sauter par-dessus un pion adverse, comme le permettent les règles officielles.
- Choisir soi-même l'emplacement des 6 murs du mode Pac-Man.

## Mentions

Ce projet étudiant n'est ni affilié aux éditeurs de Quoridor et de Pac-Man, ni approuvé par eux. Ces noms sont des marques de leurs propriétaires respectifs.
