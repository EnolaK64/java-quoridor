package model;


import model.GhostPlayer;
import model.PacmanPlayer;
import model.PawnPlayer;

import java.util.ArrayList;

public class Game {
    private static final int GUM_STEPS = 3;
    public static final int FOUR_PLAYERS_WALLS = 5; // public : l'ecran de configuration l'affiche
    private Board m_board;
    private ArrayList<PlayerModel> m_players = new ArrayList<>();
    private ArrayList<GameObserver> m_observers = new ArrayList<>();
    private GameConfig m_config;
    private boolean m_gameEnded;
    private PlayerModel m_winner;
    private int m_currentPlayerIndex;
    private WallPlacingStrategy m_strategy;
    private GameMode m_gameMode;
    private int m_steps;
    private ArrayList<Position> m_startPositions = new ArrayList<>();
    private PacmanPlayer m_pacman; // null en mode classique

    public void addObserver(GameObserver observer) {
        m_observers.add(observer);
    }

    private void notifyNewGame() {
        for (GameObserver o : m_observers) o.updateNewGame();
    }

    private void notifyGameEnded() {
        for (GameObserver o : m_observers) o.updateGameEnded(m_winner);
    }

    private void notifyBackToMenu() {
        for (GameObserver o : m_observers) o.updateBackToMenu();
    }

    public void setupNewGame(GameConfig config) {
        m_config = config;
        m_gameMode = config.getGameMode();
        m_board = new Board(config.getBoardSize());
        // on repart de listes vides : sinon les joueurs de la partie précédente s'accumulent
        m_players.clear();
        m_startPositions.clear();
        m_pacman = null;
        m_gameEnded = false;
        m_winner = null;
        m_currentPlayerIndex = 0;

        if (m_gameMode == GameMode.NORMAL) {
            setupNormal(config.getNumberPlayer(), config.getNumberWalls());
        } else {
            setWallPlacingStrategy(config.getPlacingStrategy());
            setupPacman();
        }

        m_steps = getCurrentPlayer().getStepsForTurn(this);

        notifyNewGame();
        // apres notifyNewGame : la vue du plateau vient d'etre créée et abonnée aux joueurs
        getCurrentPlayer().notifyHumanTurn();
    }

    // walls : nombre de murs de chaque joueur, choisi dans l'ecran de configuration ;
    // a 4 joueurs, la regle officielle impose 5 murs chacun
    public void setupNormal(int numberPlayers, int walls) {
        if (numberPlayers == 4) {
            walls = FOUR_PLAYERS_WALLS;
        }
        addPlayer(new PawnPlayer(Side.NORTH, walls));
        addPlayer(new PawnPlayer(Side.SOUTH, walls));
        if (numberPlayers == 4) {
            addPlayer(new PawnPlayer(Side.EAST, walls));
            addPlayer(new PawnPlayer(Side.WEST, walls));
        }
    }

    public void setupPacman() {
        int size = m_board.getBoardWidth();
        int middle = size / 2;
        m_pacman = new PacmanPlayer(Side.MIDDLE);
        addPlayer(m_pacman);
        addPlayer(new GhostPlayer(Side.WEST));
        addPlayer(new GhostPlayer(Side.EAST));
        addPlayer(new GhostPlayer(Side.NORTH));
        addPlayer(new GhostPlayer(Side.SOUTH));
        m_board.placeGum(new Position(1, 1));
        m_board.placeGum(new Position(size - 2, size - 2));
        m_board.placeGum(new Position(1, size - 2));
        m_board.placeGum(new Position(size - 2 , 1));

        if (m_strategy != null) {
            for (Wall wall : m_strategy.getWallsToPlace()) {
                m_board.placeWall(wall);
            }
        }
    }

    public void restartGame() {
        setupNewGame(m_config);
    }

    public void backToMenu() {
        notifyBackToMenu();
    }


    private void addPlayer(PlayerModel player) {
        Position position = m_board.sideAsPosition(player.getStartingSide());
        player.setPosition(position);
        m_board.addPawn(player, position);
        m_players.add(player);
        m_startPositions.add(position);
    }


    public Board getBoard() {
        return m_board;
    }

    public GameMode getGameMode() {
        return m_gameMode;
    }

    // pac-man de la partie en cours (null en mode classique)
    public PacmanPlayer getPacman() {
        return m_pacman;
    }
    
    public boolean hasWall(Wall wall){
        return m_board.hasWall(wall.getPosition(), wall.getOrientation());
    }

    public Side findSide(Position from, Position to) {
        int x = to.getX() - from.getX();
        int y = to.getY() - from.getY();
        if (x == -1 && y == 0) {
            return Side.WEST;
        }
        if (x == 1 && y == 0) {
            return Side.EAST;
        }
        if (x == 0 && y == -1) {
            return Side.NORTH;
        }
        if (x == 0 && y == 1) {
            return Side.SOUTH;
        }
        return null;
    }

    public void nextTurn() {
        // on passe au joueur suivant en sautant les joueurs morts ;
        // au plus un tour complet pour ne jamais boucler a l'infini
        getCurrentPlayer().endTurn();
        int tries = 0;
        do {
            m_currentPlayerIndex = (m_currentPlayerIndex + 1) % m_players.size();
            tries++;
        } while (!getCurrentPlayer().isAlive() && tries < m_players.size());

        m_steps = getCurrentPlayer().getStepsForTurn(this);
        getCurrentPlayer().notifyHumanTurn();
    }

    public boolean moveTo(Position destination) {
        if (this.m_gameEnded) {
            return false;
        }
        PlayerModel player = getCurrentPlayer();
        Position position = player.getPosition();

        Side side = findSide(position, destination);
        if (side == null) {
            return false;
        }
        if (m_gameMode == GameMode.NORMAL) {
            return moveNormal(player, position, destination, side);
        }
        return movePacman(player, position, destination, side);
    }

    private boolean moveNormal(PlayerModel player, Position position, Position destination, Side side) {
        if (!m_board.canMove(position, side)) {
            return false;
        }

        if (m_board.canMove(position, side)) {
            m_board.movePawn(position, destination);

            player.incrementMove();
        }
        if (m_board.isOnSide(player, player.getGoalSide())) {
            endGame(player);
        } else {
            nextTurn();
        }
        return true;
    }

    private boolean movePacman(PlayerModel player, Position position, Position destination, Side side) {
        // murs, pac-gomme interdite aux fantomes, case occupee par un pion que ce joueur n'a pas le droit d'atteindre
        if (!m_board.canMove(position, side)) {
            return false;
        }
        player.incrementMove();

        // case occupee : c'est le pion qui se deplace qui sait ce qui se passe (double dispatch)
        PlayerModel otherPawn = m_board.getPawnAt(destination);
        if (otherPawn != null && player.moveOnto(otherPawn, this)) {
            return true; // pac-man attrape : manche reinitialisee ou partie terminee
        }
        m_board.movePawn(position, destination);

        // seul pac-man peut arriver ici (canWalkOnGum)
        if (m_board.hasGum(destination)) {
            m_board.removeGum(destination);
            player.eatGum();
            if (m_board.getRemainingGums() == 0) {
                endGame(player);
                return true;
            }
            // pac-man s'arrete sur la pac-gomme et repart de cette case
            // avec exactement GUM_STEPS cases bonus : ce pas-ci n'est pas decompte
            m_steps = GUM_STEPS;
            getCurrentPlayer().notifyHumanTurn();
            return true;
        }

        // le pion a fait un pas : s'il lui en reste, il rejoue,
        // sinon on passe au joueur suivant
        m_steps--;
        if (m_steps > 0) {
            // meme joueur : on previent la vue pour qu'elle redessine le plateau
            // et recalcule les cases accessibles depuis la nouvelle position
            getCurrentPlayer().notifyHumanTurn();
        } else {
            nextTurn(); // nextTurn previent deja la vue
        }
        return false;
    }

    // appele par GhostPlayer.getStepsForTurn : le fantome voit-il pac-man en ligne droite ?
    boolean seesPacman(PlayerModel ghost) {
        return m_pacman != null && m_board.hasLineOfSight(ghost.getPosition(), m_pacman.getPosition());
    }

    // appele par GhostPlayer.reachedByPacman : le fantome mange est retire du plateau
    void ghostEaten(PlayerModel ghost) {
        ghost.decreaseLives();
        m_board.removePawn(ghost);
    }

    // appele par PacmanPlayer.reachedByGhost : pac-man perd une vie,
    // les fantomes gagnent s'il n'en a plus, sinon on recommence une manche
    void pacmanCaught(PlayerModel pacman, PlayerModel ghost) {
        pacman.decreaseLives();
        if (!pacman.isAlive()) {
            endGame(ghost);
        } else {
            resetRound();
        }
    }


    public boolean placeWall(Wall wall) {
        if (m_gameEnded || !canPlaceWall(wall)) {
            return false; // mur refuse : le joueur rejoue
        }
        PlayerModel player = getCurrentPlayer();
        player.decreaseRemainingWalls();
        m_board.placeWall(wall);
        nextTurn();
        return true;
    }

    public void setWallPlacingStrategy(WallPlacingStrategy strategy) {
        m_strategy = strategy;
    }

    public ArrayList<PlayerModel> getPlayers() {
        return new ArrayList<>(m_players); // copie : la vue ne peut pas modifier la liste du modèle
    }

    public PlayerModel getCurrentPlayer() {
        return m_players.get(m_currentPlayerIndex);
    }

    private void endGame(PlayerModel winner) {
        m_gameEnded = true;
        m_winner = winner;
        notifyGameEnded();
    }

    private void resetRound() {
        for (int i = 0; i < m_players.size(); i++) {
            PlayerModel player = m_players.get(i);
            m_board.removePawn(player);
            player.revive();
            player.setPosition(m_startPositions.get(i));
            m_board.addPawn(player, m_startPositions.get(i));
        }
        m_currentPlayerIndex = 0; //for pacman
        m_steps = getCurrentPlayer().getStepsForTurn(this);
        getCurrentPlayer().notifyHumanTurn();

    }

    /**
     * Le joueur courant peut-il poser ce mur ?
     * Il lui reste des murs, le mur ne chevauche ni ne croise un autre mur,
     * et il laisse a chaque joueur un chemin vers son cote d'arrivee (regle officielle).
     */
    public boolean canPlaceWall(Wall wall) {
        if (getCurrentPlayer().getRemainingWalls() <= 0 || !m_board.canPlaceWall(wall)) {
            return false;
        }
        m_board.placeWall(wall); // mur d'essai
        boolean everyoneCanReach = true;
        for (PlayerModel player : m_players) {
            if (!m_board.canReach(player.getPosition(), player.getGoalSide())) {
                everyoneCanReach = false;
            }
        }
        m_board.removeWall(wall); // on annule l'essai
        return everyoneCanReach;
    }

}