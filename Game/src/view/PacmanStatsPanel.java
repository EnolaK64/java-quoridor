package view;

import model.Game;
import model.PacmanPlayer;
import model.PlayerModel;
import model.Side;

/**
 * Statistiques du mode Pac-Man : vies et pac-gommes de pac-man,
 * deplacements de chacun, et fantomes manges.
 */
public class PacmanStatsPanel extends GameStatsPanel {

    public PacmanStatsPanel(Game gameModel) {
        super(gameModel, "Partie Pac-Man");
    }

    @Override
    protected void fillContent() {
        PacmanPlayer pacman = m_gameModel.getPacman();
        int gumsEaten = pacman.getGumsEaten();
        int totalGums = gumsEaten + m_gameModel.getBoard().getRemainingGums();

        // le panneau est rafraichi a chaque pas (updateHumanTurn)
        PlayerModel current = m_gameModel.getCurrentPlayer();
        String currentName = (current == pacman) ? "Pac-Man" : "Fantôme " + sideName(current.getStartingSide());
        addHeader("Au tour de");
        addLine(currentName, GameBoardPanel.pawnColor(current.getStartingSide()));

        addHeader("Pac-Man");
        addLine("Vies : " + pacman.getLives(), GameBoardPanel.pawnColor(pacman.getStartingSide()));
        addLine("Pac-gommes : " + gumsEaten + " / " + totalGums);
        addLine("Déplacements : " + pacman.getMoveCount());

        addHeader("Fantômes");
        for (PlayerModel player : m_gameModel.getPlayers()) {
            if (player == pacman) {
                continue; // pac-man est deja affiche au-dessus
            }
            Side side = player.getStartingSide();
            String state = player.isAlive()
                    ? player.getMoveCount() + " dépl."
                    : "mangé";
            addLine(sideName(side) + " : " + state, GameBoardPanel.pawnColor(side));
        }
    }
}
