package model;


import java.util.ArrayList;
public class Game {
    private Board m_board;
    private ArrayList<PlayerModel> m_players = new ArrayList<>();
    private ArrayList<GameObserver> m_observers = new ArrayList<>();
    private GameConfig m_config;
    private boolean m_gameEnded;

    private PlayerModel m_winner;
    private int m_currentPlayerIndex;
    private int m_round;
    private WallPlacingStrategy m_strategy;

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
        int numberPlayers = config.getNumberPlayer();
        int walls = 20/numberPlayers;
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
        notifyNewGame();
    }

    public void restartGame() {
        setupNewGame(m_config);
    }


    private Position startPosition(Side side) {
        int boardSize = m_board.getBoardWidth();
        int middle = boardSizesize/2;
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
    private void addPlayer(Side startingSide, int walls) {
        PawnPlayer player = new PawnPlayer(startingSide, walls);
        player.setPosition(startPosition(startingSide))
        m_board.addPawn(player);
        m_players.add(player);
    }

    public Board getBoard(){
        return m_board;
    }
    public int getRound(){
        return m_round;
    }
    public PlayerModel getWinner() {
        return m_winner;
    }

    public boolean isGameEnded(){
        return m_gameEnded;
    }

    public Side findSide(Position from, Position to){
        int x = from.getX() - to.getX();
        int y = from.getY() - to.getY();
        if(x == -1 && y == 0) {return Side.WEST;}
        if(x == 1 && y == 0) {return Side.EAST;}
        if(x == 0 && y == -1) {return Side.NORTH;}
        if(x == 0 && y == 1) {return Side.SOUTH;}
        return null;
    }

    public boolean moveTo(Position destination) {
        if(this.m_gameEnded) {
            return false;
        }
        PlayerModel player = getCurrentPlayer();
        Position position = player.getPosition();

        Side side = findSide(position, destination);
        if(side == null){
            return false;
        }
        if(!m_board.canMove(position, side)) {
            return false;
        }

        if(m_board.canMove(position, side)) {
            m_board.movePawn(position, destination);
        }

        if(m_board.isOnSide(player, player.getGoalSide()){
            m_gameEnded = true;
            m_winner = player;
            notifyGameEnded(player);
        }
        return true;
    }

    public void placeWall(ActionWall wall){
        if(m_gameEnded) {
            return false;
        }
        PlayerModel player = getCurrentPlayer();
        if(player.getRemainingWalls() <= 0) {
            return false;
        }


        m_board.placeWall(action.getWallPosition(),action.getOrientation());
        return true;
    }

    public WallPlacingStrategy setWallPlacingStrategy(WallPlacingStrategy strategy){
        m_strategy = strategy;
    }
    public PlayerModel getCurrentPlayer() {
        return m_players.get(m_currentPlayerIndex);
    }

    public void incrementRound(int amount){
        m_round = m_round + amount;
    }

}