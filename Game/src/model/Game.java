package model;


import src.model.GhostPlayer;
import src.model.PacmanPlayer;
import src.model.PawnPlayer;

import java.util.ArrayList;

public class Game {
    private static final int GUM_STEPS = 3;
    private Board m_board;
    private ArrayList<PlayerModel> m_players = new ArrayList<>();
    private ArrayList<GameObserver> m_observers = new ArrayList<>();
    private GameConfig m_config;
    private boolean m_gameEnded;
    private PlayerModel m_winner;
    private int m_currentPlayerIndex;
    private int m_round;
    private WallPlacingStrategy m_strategy;
    private GameMode m_gameMode;
    private int m_steps;
    private ArrayList<Position> m_startPositions = new ArrayList<>();
    
    public void addObserver(GameObserver observer) {
        m_observers.add(observer);
    }
    
    private void notifyNewGame() {
        for (GameObserver o : m_observers) o.updateNewGame();
    }
    
    private void notifyGameEnded() {
        for (GameObserver o : m_observers) o.updateGameEnded(m_winner);
    }
    
    public void setupNewGame(GameConfig config) {
        m_config = config;
        m_gameMode = config.getGameMode();
        m_board = new Board(config.getBoardSize());
        m_gameEnded = false;
        m_winner = null;
        m_currentPlayerIndex = 0;
        m_round = 0;
        if (m_gameMode == GameMode.NORMAL) {
            setupNormal(config.getNumberPlayer());
            /*int walls = 20/numberPlayers;
            //
            if(numberPlayers == 2) {
                addPlayer(Side.NORTH, walls);
                addPlayer(Side.SOUTH, walls);
            } else {
                addPlayer(Side.NORTH, walls);
                addPlayer(Side.EAST, walls);
                addPlayer(Side.SOUTH, walls);
                addPlayer(Side.WEST, walls);
            }
        }
        else{
            setupPacman();
            int walls = 0;
            addPlayer(Side.NORTH, walls);
            addPlayer(Side.EAST, walls);
            addPlayer(Side.SOUTH, walls);
            addPlayer(Side.WEST, walls);
        }*/
            m_steps = getCurrentPlayer().getMaxSteps();
            notifyNewGame();
        }
    }
    
    public void setupNormal(int numberPlayers) {
        int walls = 20 / numberPlayers;     // 10 each with 2 players, 5 each with 4
        addPlayer(new PawnPlayer(Side.NORTH, walls), startPosition(Side.NORTH));
        addPlayer(new PawnPlayer(Side.SOUTH, walls), startPosition(Side.SOUTH));
        if (numberPlayers == 4) {
            addPlayer(new PawnPlayer(Side.EAST, walls), startPosition(Side.EAST));
            addPlayer(new PawnPlayer(Side.WEST, walls), startPosition(Side.WEST));
        }
    }
    
    public void setupPacman() {
        int size = m_board.getBoardWidth();
        int middle = size / 2;
        addPlayer(new PacmanPlayer(Side.MIDDLE), new Position(middle, middle));
        addPlayer(new GhostPlayer(Side.WEST), new Position(0, 0));
        addPlayer(new GhostPlayer(Side.EAST), new Position(size - 1, 0));
        addPlayer(new GhostPlayer(Side.NORTH), new Position(0, size - 1));
        addPlayer(new GhostPlayer(Side.SOUTH), new Position(size - 1, size - 1));
        m_board.placeGum(new Position(middle, 1));
        m_board.placeGum(new Position(middle, size - 2));
        m_board.placeGum(new Position(1, middle));
        m_board.placeGum(new Position(size - 2, middle));
        
        if (m_strategy != null) {
            for (ActionWall wall : m_strategy.getWallsToPlace()) {
                m_board.placeWall(wall.getPosition(), wall.getOrientation());
            }
        }
    }
    
    public void restartGame() {
        setupNewGame(m_config);
    }
    
    
    private Position startPosition(Side side) {
        int size = m_board.getBoardWidth();
        int middle = size / 2;
        switch (side) {
            case NORTH:
                return new Position(middle, 0);
            case SOUTH:
                return new Position(middle, size - 1);
            case WEST:
                return new Position(0, middle);
            default:
                return new Position(size - 1, middle);
        }
    }
    
    private void addPlayer(PlayerModel player, Position position) {
        player.setPosition(position);
        m_board.addPawn(player, position);
        m_players.add(player);
        m_startPositions.add(position);
    }
    
    
    public Board getBoard() {
        return m_board;
    }
    
    public int getRound() {
        return m_round;
    }
    
    public PlayerModel getWinner() {
        return m_winner;
    }
    
    public boolean isGameEnded() {
        return m_gameEnded;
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
        while (getCurrentPlayer().isAlive()) {
            m_currentPlayerIndex = (m_currentPlayerIndex + 1) % m_players.size();
            if (m_currentPlayerIndex == 0) {
                incrementRound(1);
            }
            m_steps = getCurrentPlayer().getMaxSteps();
        }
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
        /*if(!m_board.canMove(position, side)) {
            return false;
        }

        if(m_board.canMove(position, side)) {
            m_board.movePawn(position, destination);
        }

        if(m_board.isOnSide(player, player.getGoalSide()){
            m_gameEnded = true;
            m_winner = player;
            notifyGameEnded();
        }
        return true;*/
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
        PlayerModel otherPawn = m_board.getPawnAt(destination);
        if (player instanceof PacmanPlayer pacman) {
            if (otherPawn != null) {
                otherPawn.decreaseLives();
                m_board.removePawn(otherPawn);
            }
            m_board.movePawn(position, destination);
            pacman.incrementMove();
            
            if (m_board.hasGum(destination)) {
                m_board.removeGum(destination);
                pacman.eatGum();
                m_steps = GUM_STEPS;
                if (m_board.getRemainingGums() == 0) {
                    endGame(pacman);
                    return true;
                }
            }
        } else {
            if (m_board.hasGum(destination)) {
                return false;
            }
            if (otherPawn != null && !(otherPawn instanceof PacmanPlayer)) {
                return false;
            }
            player.incrementMove();
            if (otherPawn != null) {
                //catch pacman;
                otherPawn.decreaseLives();
                if (!otherPawn.isAlive()) {
                    endGame(player);              //ghosts win
                } else {
                    resetRound();
                }
                return true;
            }
            m_board.movePawn(position, destination);
        }
        return false;
    }
    
    
    public boolean placeWall(ActionWall wall) {
        if (m_gameEnded) {
            return false;
        }
        PlayerModel player = getCurrentPlayer();
        if (player.getRemainingWalls() <= 0) {
            return false;
        }

        return m_board.placeWall(wall.getPosition(), wall.getOrientation());
    }
    
    public void setWallPlacingStrategy(WallPlacingStrategy strategy) {
        m_strategy = strategy;
    }
    
    public PlayerModel getCurrentPlayer() {
        return m_players.get(m_currentPlayerIndex);
    }
    
    public void incrementRound(int amount) {
        m_round = m_round + amount;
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
        m_steps = getCurrentPlayer().getMaxSteps();
        
    }
    
    public boolean canPlaceWall(Wall wall) {
        return m_board.canPlaceWall(wall);
    }
    
}