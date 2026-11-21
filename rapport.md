## Rapport de justification des choix de conception UML

Ce document présente les principaux choix architecturaux et de conception retenus pour notre application, tels qu'illustrés dans le diagramme de classes PlantUML. L'objectif de cette modélisation est de favoriser la modularité, la maintenabilité et l'efficacité d'exécution tout en respectant l'architecture MVC.

---

### 1. Découplage de l'interface graphique via le patron *Observer*

Pour éviter que les classes du domaine métier (`model`) ne dépendent directement des composants graphiques (`view`), la communication des événements du jeu vers l'affichage repose sur le patron de conception **Observateur** (*Observer*).

* **Observation de l'état global de la partie (`GameObserver`)** : des classes telles que `Window` et `GamePanel` implémentent `GameObserver` afin d'être notifiées des changements majeurs du cycle de vie de la partie (`updateNewGame()`, `updateGameEnded(...)`). La vue peut ainsi réagir de manière réactive sans que la logique du jeu ait à connaître l'implémentation concrète de l'interface.
* **Observation du tour de jeu (`TurnObserver`)** : la classe `GamePanel` implémente également `TurnObserver` pour signaler à la couche de présentation qu'une action est attendue ou qu'un tour vient de s'achever (`updateHumanTurn()`, `updateEndTurn(...)`).
* **Avantage architectural** : ce mécanisme limite le couplage entre le modèle et la vue, facilite l'évolution de l'interface utilisateur.

---

### 2. Flexibilité des comportements grâce au patron *Strategy*

Afin d'éviter l'accumulation de conditions complexes et de faciliter l'ajout de nouveaux comportements, deux hiérarchies fondées sur le patron **Strategy** ont été introduites dans le package `model` :

* **Stratégies de déplacement (`MovingStrategy`)** : cette interface définit la méthode `getNextMove(board : Board) : Action` et est déclinée en plusieurs implémentations concrètes (`PawnStrategy`, `PacmanStrategy`, ainsi que différents niveaux de stratégies pour les fantômes : `Level1GhostStrategy`, `Level2GhostStrategy`). Associée à `BotPlayer` (via `-m_botStrategy`), cette structure permet de faire varier dynamiquement l'intelligence ou le comportement de déplacement des entités automatisées sans altérer la classe du joueur.
* **Stratégies de placement de murs (`WallPlacingStrategy`)** : déclinée en `FixedWallPlacing`, `RandomWallPlacing` et `ManualWallPlacing` , elle de définir les différentes configura-m_botStrategytion des placement des mur pour la version pacman.
* **Avantage architectural** : le système respecte le principe ouvert/fermé (*Open/Closed Principle*), puisqu'il devient possible d'introduire de nouvelles règles de décision ou de nouveaux niveaux de difficulté en ajoutant simplement une nouvelle classe implémentant l'interface correspondante.

---

### 3. Dénormalisation contrôlée et données dérivées pour simplifier l'accès

Bien que certaines informations puissent être recalculées à partir d'autres structures du modèle, le choix a été fait de conserver certains attributs dérivés ou résumés afin de privilégier la simplicité d'usage et les performances :

* **Comptage des pac-gommes sur le plateau (`Board`)** : le plateau maintient l'attribut `-m_gums : int` et expose `getRemainingGums() : int`. Plutôt que de parcourir l'ensemble des cases (`Slot`) du plateau à chaque vérification pour savoir s'il reste des gommes à collecter, cette information est immédiatement accessible en temps constant.
* **Autres indicateurs d'état** : de la même manière, des attributs comme `-m_remainingWalls : int` dans `PlayerModel` ou `-m_round : int` dans `Game` évitent des calculs répétitifs ou des parcours de collections inutiles lors des vérifications de règles ou d'affichage.
* **Compromis de conception** : cette légère redondance d'information améliore la lisibilité et la rapidité des requêtes d'état, à condition de veiller rigoureusement à la cohérence de ces attributs lors des opérations qui modifient l'état du jeu (par exemple lors de la consommation d'une gomme ou du placement d'un mur).

---

### 4. Remarques complémentaires sur les points de vigilance du diagramme

* **Création d'objets par une interface (`MovingStrategy ..> Action : <<creates>>`)** : dans un diagramme de classes UML, une dépendance `<<creates>>` sur l'interface signifie que les classes concrètes qui l'implémentent instancient un objet `Action` lors de l'exécution de `getNextMove(...)` ; il est toutefois encore plus précis de porter ou de vérifier cette dépendance sur les classes concrètes si l'interface elle-même ne réalise pas l'instanciation.
* **Interactions entre classes du modèle** : il est tout à fait légitime qu'une classe du `model` (comme `PlayerModel` / `BotPlayer`) délègue une décision à une autre classe ou interface du `model` (comme une stratégie), dès lors que la responsabilité reste confinée à la logique métier.
* **Instanciation de `Vector2D**` : si `PlayerModel` crée effectivement un `Vector2D` au moment de produire une action, ajouter une dépendance `<<creates>>` (ou `<<uses>>`) entre `PlayerModel` et `Vector2D` reflétera fidèlement le code. *(À noter également quelques petits détails à harmoniser dans le diagramme, tels que l'orthographe de certains noms d'attributs ou types comme `ObserverTurn` / `TurnObserver`, `m_paws` / `m_pawn`, ou l'héritage de `MovingStrategy` vis-à-vis de `WallPlacingStrategy`.)*

---

Souhaitez-vous que j'adapte ce rapport à un plan académique précis (par exemple avec des sections *Contexte*, *Architecture*, *Patrons de conception* et *Limites et perspectives*) ?