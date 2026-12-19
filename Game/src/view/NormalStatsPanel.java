package view;

import model.Game;
import model.PlayerModel;
import model.Side;

/**
 * Statistiques du mode classique : joueur dont c'est le tour,
 * nombre de murs restants et nombre de deplacements de chaque pion.
 */
public class NormalStatsPanel extends GameStatsPanel {

    public NormalStatsPanel(Game gameModel) {
        super(gameModel, "Partie classique");
    }

    @Override
    protected void fillContent() {
        // le panneau est rafraichi a chaque changement de tour (updateHumanTurn)
        Side currentSide = m_gameModel.getCurrentPlayer().getStartingSide();
        addHeader("Au tour de");
        addLine(sideName(currentSide), GameBoardPanel.pawnColor(currentSide));

        addHeader("Murs restants");
        for (PlayerModel player : m_gameModel.getPlayers()) {
            Side side = player.getStartingSide();
            addLine(sideName(side) + " : " + player.getRemainingWalls(), GameBoardPanel.pawnColor(side));
        }

        addHeader("Déplacements");
        for (PlayerModel player : m_gameModel.getPlayers()) {
            Side side = player.getStartingSide();
            addLine(sideName(side) + " : " + player.getMoveCount(), GameBoardPanel.pawnColor(side));
        }
    }
}
