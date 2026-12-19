# Mode d'emploi : compiler et lancer Quoridor

L'application est un programme Java avec une interface graphique Swing.
Elle n'a besoin d'aucune bibliothèque externe et ne s'installe pas : il suffit de la compiler puis de la lancer.

## Prérequis

- **JDK 21 ou plus récent** (le code utilise des `switch` sur des enums avec des noms qualifiés, disponibles depuis Java 21).
- Vérifier la version installée :

  ```bash
  java -version
  javac -version
  ```

## Récupérer le projet

```bash
git clone https://git.unistra.fr/chuluunkhuu-vasilescu/a31-quoridor.git
cd a31-quoridor
git checkout rendu2
```

Toutes les commandes ci-dessous se lancent **depuis la racine du dépôt** (le dossier qui contient ce fichier).

## Structure

```
Game/src/
├── Main.java          point d'entrée (méthode main)
├── controller/        GameController
├── model/             règles du jeu (Game, Board, joueurs...)
└── view/              interface Swing (fenêtre, écrans, plateau)
```

## Compiler et lancer (Linux)

Compiler (les fichiers `.class` sont placés dans `out/`, ignoré par git) :

```bash
javac -d out $(find Game/src -name "*.java")
```

Lancer :

```bash
java -cp out Main
```

## Avec IntelliJ IDEA

1. `File > Open...` et choisir le dossier du dépôt.
2. `File > Project Structure > Project` : choisir un SDK **21 ou plus récent**.
3. Ouvrir `Game/src/Main.java` et cliquer sur la flèche verte à côté de `main` (ou `Run > Run 'Main'`).

## Utilisation

1. **Écran de configuration** : choisir le mode de jeu (classique ou Pac-Man), la taille du plateau (9x9 ou 11x11),
   le nombre de joueurs et le nombre de murs par joueur, puis cliquer sur **Lancer la partie**.
   Les champs qui ne servent pas dans la configuration choisie sont grisés.
2. **Écran de jeu** : à son tour, le joueur actif clique
   - sur une case verte pour y déplacer son pion,
   - sur l'emplacement d'un mur (affiché en gris au survol) pour le poser.

   Le panneau de droite indique à qui est le tour et les statistiques de la partie.
3. **Écran de fin** : il annonce le gagnant et propose **Rejouer** (même configuration) ou **Retour au menu**.
