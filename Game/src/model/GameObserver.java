package model;

public interface GameObserver {
    public void updateGameEnded(PlayerModel winner);

    public void updateNewGame();

    public void updateBackToMenu();

}
