# Rapport – 2ème rendu

Ce rapport présente les choix de conception faits depuis le 1er rendu et explique pourquoi certains choix annoncés au 1er rendu ont évolué. Le diagramme de classes `diagram.puml` représente l'application telle qu'elle est codée sur cette branche.

---

## 1. Ce qui est fait

| Règle | Niveau atteint |
| --- | --- |
| C1 – Taille du plateau (9×9 ou 11×11) | 2 |
| C2 – Nombre de murs (8, 10 ou 12 par joueur) | 2 |
| C3 – Placement des murs (pas de mur sur un autre mur, pas de mur qui enferme un joueur) | 3 |
| C4 – Déplacement des pions (les murs bloquent) | 2 |
| C5 – Détection de la fin de partie | fait |
| C6 – Recommencer une partie sans relancer l'application | 2 |
| D1 – Partie à 4 joueurs | fait |
| F1 – Placement des 6 murs en mode Pac-Man | 2 (fixe, comme la figure A des règles, ou aléatoire) |
| F2 – Déplacement de Pac-Man (2 cases, 3 après une pac-gomme) | 2 |
| F3 – Déplacement des fantômes (2 cases avec Pac-Man en ligne de mire) | 2 |
| F4 – Manger un fantôme (il est éliminé) | 1 |
| F5 – Manger Pac-Man (vie perdue, plateau réinitialisé sauf les pac-gommes) | 2 |
| F6 – Conditions de victoire (pac-gommes / vies) | 2 |
| G1 – Écran de configuration | fait (sans l'option « contre l'ordinateur ») |
| G3 – Écran principal | fait |
| G4 – Écran de fin (gagnant, scores de Pac-Man et des fantômes, rejouer) | fait |

Le détail de ce qui n'est pas fait est donné en partie 5.

---

## 2. Évolutions par rapport au 1er rendu

### 2.1 Les pions sont les joueurs (suppression de `Slot`, `PawnModel` et `PawnType`)

Au 1er rendu, le plateau était un tableau de cases `Slot`, chacune contenant un `PawnModel` typé par l'énumération `PawnType` (PACMAN, GHOST, PAWN).

Nous avons supprimé ces trois classes :
- **Un joueur n'a qu'un pion.** `PawnModel` doublait donc `PlayerModel` sans rien apporter. La position est maintenant portée directement par `PlayerModel`.
- **`PawnType` obligeait à tester le type** (`if (type == PACMAN) ... else ...`) partout où les règles diffèrent. Nous l'avons remplacé par des sous-classes de `PlayerModel` (`PawnPlayer`, `PacmanPlayer`, `GhostPlayer`) qui portent leurs propres règles (voir 3.1).
- **`Board` garde des listes plutôt qu'une grille de `Slot`** : la liste des pions (`m_pawns`), celle des murs (`m_walls`) et celle des cases contenant une pac-gomme (`m_gumsOnBoard`). Une case du plateau n'a pas de comportement propre : une `Position` suffit pour la désigner. `Position` redéfinit `equals` et `hashCode` pour pouvoir être cherchée dans ces listes.

Conséquence sur le point 3 du 1er rendu (« dénormalisation ») : le compteur `m_gums` a disparu. Le nombre de pac-gommes restantes est la taille de la liste `m_gumsOnBoard`, ce qui supprime le risque d'incohérence entre le compteur et le plateau.

### 2.2 `Vector2D` et `Direction` remplacés par `Position` et `Side`

- `Position` (x, y) remplace `Vector2D` : nous n'avions besoin que de coordonnées, pas d'opérations vectorielles.
- `Side` (NORTH, SOUTH, EAST, WEST, MIDDLE) remplace `Direction`. Elle sert à la fois de côté de départ d'un joueur (MIDDLE pour Pac-Man) et de direction d'un déplacement d'une case.

### 2.3 Suppression de `Action` / `ActionPawn`

Le contrôleur transmet directement au modèle ce que l'utilisateur a choisi : la case d'arrivée (`GameController.movePawn(Position)`) ou le mur (`GameController.placeWall(Wall)`). C'est `Game` qui vérifie que le coup est légal. Les classes `Action` n'apportaient qu'une couche d'emballage supplémentaire.

`ActionWall` a aussi été supprimée : elle contenait exactement les mêmes informations que `Wall` (une position et une orientation). La stratégie de placement des murs renvoie donc directement des `Wall` (voir 3.6).

### 2.4 Abandon du joueur ordinateur (partie E)

La partie E est devenue optionnelle et nous avons choisi de ne pas la faire, pour nous concentrer sur les règles du jeu et l'interface. `HumanPlayer`, `BotPlayer`, `MovingStrategy` et les stratégies de fantômes (`Level1GhostStrategy`, `Level2GhostStrategy`, `PacmanStrategy`, `PawnStrategy`) ont donc été retirées du code et du diagramme.

Le patron Strategy prévu au 1er rendu resterait la bonne approche pour l'ajouter : un `BotPlayer` qui délègue le choix de son coup à une `MovingStrategy`.

### 2.5 Organisation de la vue

- **`InterfacePanelFactory` est remplacée par un `CardLayout`** dans `GameWindow`. La fenêtre passe d'un écran à l'autre (configuration, partie, fin de partie) en réagissant aux notifications du modèle.
- **`GamePanel` est découpé** en plusieurs classes, chacune avec un rôle :
  - `GameBoardPanel` : le plateau (cases et murs) ;
  - `CellButton` : une case, qui dessine le pion et la pac-gomme ;
  - `GameStatsPanel` et ses deux sous-classes `NormalStatsPanel` / `PacmanStatsPanel` : le panneau d'informations à côté du plateau, différent selon le mode ;
  - `GameEndPanel` : l'écran de fin, avec le gagnant et les boutons « Rejouer » et « Retour au menu ». En mode classique, il affiche les déplacements et les murs posés par le gagnant. En mode Pac-Man, il affiche le score de Pac-Man (pac-gommes mangées, `PacmanPlayer.getGumsEaten()`) et celui des fantômes (nombre de fois où ils ont mangé Pac-Man, `PacmanPlayer.getTimesCaught()`). Ces scores ne changent pas les conditions de victoire : comme dans les règles, ils indiquent seulement comment s'est passée la partie ;
  - `GameConfigurationPanel` : l'écran de configuration.
- **`GameObserver` a une notification de plus**, `updateBackToMenu()`, pour revenir à l'écran de configuration.
- `TurnObserver.updateEndTurn` a été retirée : `updateHumanTurn` suffit pour que la vue se mette à jour à chaque coup.

---

## 3. Nouveaux choix de conception

### Patrons de conception utilisés

| Patron | Où dans le code | Section |
| --- | --- | --- |
| **MVC** | packages `model`, `view`, `controller` | 3.9 |
| **Observer** | `GameObserver` (observé par `GameWindow`), `TurnObserver` (observé par `GameBoardPanel`) | 3.9 |
| **Strategy** | `WallPlacingStrategy`, avec `FixedWallPlacing` et `RandomWallPlacing` | 3.6 |
| **Méthode patron** (*Template Method*) | `GameStatsPanel.refresh()` → `fillContent()`, redéfinie par `NormalStatsPanel` et `PacmanStatsPanel` | 3.5 |
| **Double dispatch** (technique de polymorphisme, à la base du patron Visiteur.) *Non abordé en cours* | `canMoveOnto` / `canBeReachedBy…`, `moveOnto` / `reachedBy…` dans `PlayerModel` et ses sous-classes | 3.1 |

Deux patrons annoncés au 1er rendu ne sont plus utilisés : la fabrique de panneaux (`InterfacePanelFactory`, remplacée par un `CardLayout`, voir 2.5) et la stratégie de déplacement des joueurs ordinateur (`MovingStrategy`, partie E abandonnée, voir 2.4).

### 3.1 Les règles propres à chaque pion : polymorphisme et double dispatch

Les règles changent selon le pion qui se déplace **et** le pion qui se trouve sur la case d'arrivée :
- Pac-Man peut aller sur un fantôme seulement pendant son bonus de pac-gomme, et il le mange ;
- un fantôme peut aller sur Pac-Man, qui perd alors une vie ;
- un pion du mode classique ne peut aller sur aucun autre pion.

Pour éviter que `Game` ou `Board` testent le type des pions (`instanceof` ou `PawnType`), nous utilisons un **double dispatch** :
- **Vérification** : `Board.canMove` demande au pion qui bouge `mover.canMoveOnto(target)`. Le pion qui bouge renvoie la question au pion visé : `canBeReachedByPacman()` ou `canBeReachedByGhost()`.
- **Action** : `Game` appelle `player.moveOnto(other, game)`, qui appelle `other.reachedByPacman(...)` ou `other.reachedByGhost(...)`. Le pion atteint décide de ce qui se passe (`Game.ghostEaten` ou `Game.pacmanCaught`).

`PlayerModel` donne des comportements par défaut (rien n'est atteignable, rien ne se passe), et chaque sous-classe ne redéfinit que ce qui la concerne. `Game` ne contient aucune condition sur le type des pions : ajouter un nouveau type de pion ne demande pas de modifier `Game` (principe ouvert/fermé).

D'autres règles suivent le même principe :
- `canWalkOnGum()` : faux pour un fantôme ;
- `eatGum()` et `endTurn()` : Pac-Man active puis désactive son bonus ;
- `revive()` : un fantôme mangé revient à la manche suivante ;
- `getStepsForTurn(game)` : nombre de cases du tour (voir 3.3).

Dans la vue, en revanche, nous comparons simplement le joueur avec `game.getPacman()` (`==`) pour afficher « Pac-Man » ou « Fantôme Nord ». La vue n'applique aucune règle : elle choisit seulement un texte, et cette comparaison suffit.

### 3.2 Les déplacements de plusieurs cases se jouent case par case

Quand un pion a plusieurs cases à faire (Pac-Man 2 cases, 3 après une pac-gomme, un fantôme frénétique 2 cases), il rejoue simplement : il avance d'une case voisine à chaque clic. La vue n'affiche pas toutes les cases d'arrivée possibles.

- **Le code est plus simple et la vue n'a aucun état** : après chaque pas, elle recolore seulement les cases voisines accessibles (`refreshReachableCells`, qui utilise `Board.canMove`).
- **Le seul état est côté modèle** : le compteur `m_steps` de `Game`, diminué à chaque pas. Quand il arrive à 0, `nextTurn()` passe au joueur suivant.
- **Les règles qui dépendent du pas s'appliquent naturellement** : une pac-gomme arrête le déplacement normal et donne 3 cases de bonus, Pac-Man mange un fantôme en cours de bonus, un fantôme attrape Pac-Man dès qu'il arrive sur sa case.

### 3.3 Mode frénétique des fantômes (F3)

- `Board.hasLineOfSight(from, to)` : les deux cases sont sur la même ligne ou la même colonne, et aucun mur ne les sépare. La vérification des murs entre deux cases voisines (`isBlockedByWall`) est partagée avec `canMove`.
- `GhostPlayer.getStepsForTurn(game)` renvoie 2 si `game.seesPacman(this)`, sinon 1. `Game` appelle `getStepsForTurn` au début de chaque tour, pour tous les pions.

### 3.4 Murs qui enferment un joueur (C3 niveau 3)

Comme dans la règle officielle, un mur est refusé s'il empêche un joueur d'atteindre son côté d'arrivée.

- **`Board.canReach(start, goal)`** fait un parcours en largeur : à partir de la case du joueur, on avance de case voisine en case voisine tant qu'aucun mur ne bloque, jusqu'à trouver une case du côté d'arrivée. Elle réutilise `neighbour` et `isBlockedByWall`, déjà écrites pour la ligne de mire (3.3). Les pions ne bloquent pas le chemin, puisqu'ils se déplacent.
- **`Game.canPlaceWall(wall)`** pose le mur pour essayer, vérifie `canReach` pour chaque joueur, puis le retire (`Board.removeWall`).
- **`Game.placeWall`** appelle aussi `canPlaceWall` : la règle est garantie par le modèle, et pas seulement par la vue. Un mur refusé n'est pas décompté et le joueur rejoue.
- **Rien n'a changé dans la vue** : le survol et le clic passaient déjà par `canPlaceWall`. Un mur qui enfermerait un joueur ne s'affiche simplement plus en gris au survol.

### 3.5 Panneaux d'informations : méthode patron

`GameStatsPanel` (abstraite) gère le cadre, le titre et la mise en forme des lignes. Sa méthode `refresh()` vide le panneau puis appelle `fillContent()`, abstraite, que chaque mode redéfinit :
- `NormalStatsPanel` : joueur dont c'est le tour, murs restants, déplacements ;
- `PacmanStatsPanel` : joueur dont c'est le tour, vies et pac-gommes mangées de Pac-Man, état de chaque fantôme.

### 3.6 Placement des murs du mode Pac-Man : patron Strategy

Le patron Strategy annoncé au 1er rendu est utilisé pour placer les 6 murs du mode Pac-Man. L'interface `WallPlacingStrategy` n'a qu'une méthode, `getWallsToPlace() : List<Wall>`, et `Game` ne connaît que cette interface : il pose les murs renvoyés, sans savoir comment ils ont été choisis.

- **`FixedWallPlacing`** renvoie les 6 murs de la mise en place officielle (figure A des règles). Les positions sont prévues pour le plateau 9×9 : sur un plateau 11×11, les murs ne sont pas centrés.
- **`RandomWallPlacing`** tire les murs au hasard. Pour savoir si un mur tiré est valide, elle le pose sur un `Board` temporaire : si `Board.placeWall` le refuse (mur qui en chevauche ou en croise un autre, mur hors du plateau), elle en tire un autre. Les règles de placement des murs ne sont donc écrites qu'à un seul endroit, dans `Board` : si elles changent, la stratégie suit sans modification.
- **Un sélecteur « Placement des murs » dans l'écran de configuration** (fixe ou aléatoire, actif seulement en mode Pac-Man) : c'est un **choix volontaire**, le sujet ne le demande pas. Nous en profitons parce que le patron Strategy le rend presque gratuit : l'écran de configuration choisit seulement quel objet stratégie mettre dans `GameConfig`, sans aucune modification de `Game`. Il permet aussi de jouer les deux niveaux de F1 sans changer le code.
- Le placement manuel (`ManualWallPlacing`) se brancherait de la même façon, mais il demande un écran de placement (G2) et un état « placement des murs » dans `Game` : nous ne l'avons pas fait.

`List` plutôt qu'un tableau dans l'interface : chaque stratégie choisit sa structure (`List.of(...)`, non modifiable, pour les murs fixes ; `ArrayList` remplie au fur et à mesure pour les murs aléatoires).

### 3.7 Configuration de la partie

- `GameConfig` regroupe tous les choix de l'écran de configuration (mode, taille du plateau, nombre de joueurs, nombre de murs, stratégie de placement des murs). `Game.setupNewGame(config)` construit la partie à partir de cet objet, et le garde pour « Rejouer ».
- L'écran de configuration désactive les champs inutiles : le nombre de joueurs et de murs en mode Pac-Man, le nombre de murs à 4 joueurs, le placement des murs en mode classique.
- L'énumération `SizeBoard` porte directement le nombre de cases de chaque taille (`SMALL(9)`, `BIG(11)`, `getSize()`). Cela évite un `switch` dans `GameConfig`, et la taille est connue dès l'écran de configuration (elle sert à `RandomWallPlacing`).
- À 4 joueurs, chaque joueur a 5 murs, comme dans la règle officielle (`Game.FOUR_PLAYERS_WALLS`). Le choix 8 / 10 / 12 s'applique aux parties à 2 joueurs.

### 3.8 Une seule instance de `Game`, réinitialisée à chaque partie

`Game` est créé une seule fois, dans `Main`, pour toute la durée de l'application. Une nouvelle partie ne crée pas un nouvel objet `Game` : `setupNewGame(config)` remet le même objet à zéro (nouveau plateau, listes de joueurs vidées, compteurs remis à 0) puis place les pions selon la configuration.

Ce choix facilite le redémarrage d'une partie (C6) :
- **« Rejouer » tient en une ligne** : `restartGame()` rappelle `setupNewGame(m_config)` avec la configuration gardée de la partie précédente. Le joueur retrouve la même partie sans repasser par l'écran de configuration. En placement aléatoire, de nouveaux murs sont tirés, puisque la stratégie est appelée à nouveau.
- **Rien n'est à rebrancher** : la fenêtre (`GameWindow`) et le contrôleur (`GameController`) gardent leur référence vers le même `Game`, et la fenêtre reste abonnée comme `GameObserver`. Si l'on recréait un `Game` à chaque partie, il faudrait transmettre le nouvel objet au contrôleur et à la vue, et réabonner les observateurs.
- **La vue se reconstruit d'elle-même** : `setupNewGame` envoie `updateNewGame()`, et la fenêtre recrée le panneau du plateau, qui s'abonne aux nouveaux joueurs.
- **« Retour au menu »** fonctionne de la même façon : `backToMenu()` prévient la vue, qui réaffiche l'écran de configuration, et la partie suivante réutilise le même `Game`.

La contrepartie est de bien remettre à zéro tout l'état dans `setupNewGame` : sans `m_players.clear()`, par exemple, les joueurs de la partie précédente s'ajouteraient à ceux de la nouvelle.

### 3.9 Respect de MVC et patron Observer

- La vue ne modifie jamais le modèle : elle le lit pour s'afficher, et toutes les actions passent par `GameController`.
- Le modèle ne connaît pas la vue : il prévient ses observateurs, qu'il ne connaît qu'à travers deux interfaces du package `model`.
  - **`GameObserver`** pour le cycle de vie de la partie : `updateNewGame()`, `updateGameEnded(winner)`, `updateBackToMenu()`. `Game` garde la liste de ses observateurs ; `GameWindow` s'y abonne dans `Main` et change d'écran à chaque notification.
  - **`TurnObserver`** pour le déroulement des tours : `updateHumanTurn(player)`. Chaque `PlayerModel` garde ses observateurs ; `GameBoardPanel` s'abonne à tous les joueurs de la partie. Après chaque coup, `Game` appelle `notifyHumanTurn()` sur le joueur dont c'est le tour, et la vue relit le modèle (pions, cases accessibles, panneau d'informations).
- Grâce à ces deux interfaces, on pourrait remplacer l'interface Swing par une autre vue sans modifier le modèle.

---

## 4. Interprétations des règles du mode Pac-Man

Certains cas ne sont pas précisés par les règles. Voici nos choix :

1. **Pac-Man qui va sur un fantôme sans bonus** : les règles ne le prévoient pas. Nous l'interdisons (la case n'est pas proposée). On aurait aussi pu considérer que Pac-Man se fait attraper.
2. **Pac-Man qui mange un fantôme pendant son bonus** : les règles disent que la pac-gomme arrête le déplacement, mais ne disent rien de tel pour un fantôme mangé. Pac-Man garde donc ses cases restantes et son bonus jusqu'à la fin du tour : il peut manger plusieurs fantômes dans le même tour.
3. **Mode frénétique** :
   - les 2 cases sont 2 pas séparés : le fantôme peut tourner entre les deux, comme Pac-Man ;
   - la frénésie est décidée une seule fois, au début du tour du fantôme ;
   - un fantôme ne peut jamais passer par une pac-gomme, même au milieu de son déplacement. Les règles interdisent seulement de s'y arrêter : notre choix est plus strict, mais plus simple ;
   - les pac-gommes et Pac-Man lui-même ne coupent pas la ligne de mire, seuls les murs la coupent.
4. **Distinction visuelle entre Pac-Man et les fantômes** : chaque pion a sa couleur, et le panneau d'informations donne la légende (« Pac-Man », « Fantôme Ouest »…). Nous n'avons pas dessiné de forme différente pour Pac-Man.

---

## 5. Ce qui n'est pas fait

Par manque de temps, nous avons préféré terminer et tester les règles de niveau 1 et 2, puis seulement le niveau 3 de C3, plutôt que les autres niveaux 3 :

- **Partie E** (joueur ordinateur) : abandonnée, voir 2.4.
- **C4 niveau 3** (saut par-dessus un pion) : non fait. Il faudrait que le modèle calcule la liste des cases accessibles au lieu de vérifier seulement les cases voisines.
- **F1 niveau 3** (placement manuel des 6 murs) et **G2** (écran de placement des murs) : non faits, voir 3.6.
