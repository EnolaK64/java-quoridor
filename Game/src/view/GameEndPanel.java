package view;

import controller.GameController;
import model.Game;
import model.GameMode;
import model.PlayerModel;

import javax.swing.*;
import java.awt.*;

/**
 * Ecran de fin de partie : indique le gagnant, puis
 * - mode classique : son nombre de mouvements et de murs places ;
 * - mode Pac-Man : le score de Pac-Man (pac-gommes mangees)
 *   et celui des fantomes (nombre de fois ou ils ont mange Pac-Man).
 * La vue ne fait que consulter le modele.
 */
public class GameEndPanel extends JPanel {

    public GameEndPanel(GameController controller, Game gameModel, PlayerModel winner) {
        JLabel title = new JLabel("Partie terminée !");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f)); // Changer la taille de la police

        // mode classique : le côté du gagnant ;
        // mode Pac-Man : Pac-Man ou les fantômes
        PlayerModel pacman = gameModel.getPacman();
        String winnerName;
        if (gameModel.getGameMode() == GameMode.PACMAN) {
            winnerName = (winner == pacman) ? "Pac-Man" : "Les fantômes";
        } else {
            winnerName = GameStatsPanel.sideName(winner.getStartingSide());
        }
        JLabel winnerLabel = new JLabel("Gagnant : " + winnerName);
        winnerLabel.setFont(winnerLabel.getFont().deriveFont(Font.BOLD, 20f));
        winnerLabel.setForeground(GameBoardPanel.pawnColor(winner.getStartingSide()));

        // deux lignes de details, selon le mode
        String firstDetail;
        String secondDetail;
        if (gameModel.getGameMode() == GameMode.PACMAN) {
            firstDetail = "Score de Pac-Man : " + gameModel.getPacman().getGumsEaten() + " pac-gomme(s) mangée(s)";
            secondDetail = "Score des fantômes : Pac-Man mangé " + gameModel.getPacman().getTimesCaught() + " fois";
        } else {
            firstDetail = "Mouvements : " + winner.getMoveCount();
            secondDetail = "Murs placés : " + winner.getPlacedWalls();
        }
        JLabel firstDetailLabel = new JLabel(firstDetail);
        firstDetailLabel.setFont(firstDetailLabel.getFont().deriveFont(16f));

        JLabel secondDetailLabel = new JLabel(secondDetail);
        secondDetailLabel.setFont(secondDetailLabel.getFont().deriveFont(16f));

        // nouvelle partie avec la meme configuration (mode, taille, nombre de joueurs)
        JButton restart = new JButton("Rejouer");
        restart.addActionListener(actionEvent -> controller.restartGame());

        JButton backToMenu = new JButton("Retour au menu");
        backToMenu.addActionListener(actionEvent -> controller.backToMenu());

        // ----- Mise en page -----

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Fin de partie"),
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(8, 8, 8, 8);

        c.gridy = 0;
        content.add(title, c);
        c.gridy = 1;
        content.add(winnerLabel, c);
        c.gridy = 2;
        content.add(firstDetailLabel, c);
        c.gridy = 3;
        content.add(secondDetailLabel, c);

        // les deux boutons cote a cote
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.add(restart);
        buttons.add(backToMenu);

        c.gridy = 4;
        c.insets = new Insets(25, 8, 0, 8);
        content.add(buttons, c);

        // Le contenu est centré dans le panneau
        setLayout(new GridBagLayout());
        add(content);
    }
}
