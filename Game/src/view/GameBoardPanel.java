package view;

import controller.GameController;
import model.*;

import javax.swing.*;
import javax.swing.event.MouseInputAdapter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameBoardPanel extends JPanel implements TurnObserver {

    private JButton[] m_horizontalWalls;
    private JButton[] m_verticalWalls;
    private int m_size = 9;
    private static final int CELL_SIZE = 50;       // cote d'une case, en pixels
    private static final int WALL_THICKNESS = 12;  // epaisseur d'un mur, en pixels
    private Game m_gameModel;
    private int m_boardSize;       // nombre de grosses cases par cote
    private CellButton[] m_cells;  // grosses cases, index = y * m_boardSize + x
    private boolean[] m_reachableCells; // true = le joueur actuel peut s'y deplacer
    private GameController m_controller;
    private GameStatsPanel m_statsPanel; // statistiques de la partie, a droite (selon le mode de jeu)

    private static final Color CELL_COLOR = new Color(255, 255, 255);
    private static final Color REACHABLE_CELL_COLOR = new Color(170, 230, 170); // vert clair


    public GameBoardPanel(GameController controller, Game gameModel) {
        m_gameModel = gameModel;
        m_controller = controller;
        // la grille de la vue contient les cases ET les murs entre elles :
        // n cases -> 2n - 1 lignes/colonnes
        m_boardSize = gameModel.getBoard().getBoardWidth();
        m_size = 2 * m_boardSize - 1;
        m_cells = new CellButton[m_boardSize * m_boardSize];
        m_reachableCells = new boolean[m_boardSize * m_boardSize];
        m_horizontalWalls = new JButton[m_size * m_size * 3];
        m_verticalWalls = new JButton[m_size * m_size * 3];


        // plateau au centre, panneau d'informations a droite
        setLayout(new BorderLayout());


        JPanel panelBoard = new JPanel();
        panelBoard.setBackground(new Color(0, 0, 0));

        // chaque bouton a une taille fixe : les cases sont carrees
        // et tous les murs ont la meme epaisseur
        panelBoard.setLayout(new GridBagLayout());
        // ferme le trait de 1 px à droite et en bas du plateau
        panelBoard.setBorder(BorderFactory.createEmptyBorder(0, 0, 1, 1));

        for (int x = 0; x < m_size; x++) {
            for (int y = 0; y < m_size; y++) {
                // colonnes/lignes paires = cases, impaires = murs
                boolean isCell = x % 2 == 0 && y % 2 == 0;
                boolean isVerticalWall = x % 2 != 0 && y % 2 == 0;
                boolean isHorizontalWall = x % 2 == 0 && y % 2 != 0;
                // le reste (x et y impairs) = croisement entre deux murs

                JButton button = isCell ? new CellButton() : new JButton();
                button.setBackground(new Color(255, 255, 255));
                button.setOpaque(true);
                button.setBorderPainted(false); // pas de bordure : le trait vient du fond noir
                button.setFocusPainted(false);  // pas de rectangle de focus apres un clic

                if (isCell) {
                    int cellX = x / 2;
                    int cellY = y / 2;
                    m_cells[cellY * m_boardSize + cellX] = (CellButton) button;
                    button.addActionListener(actionEvent -> onCellClicked(cellX, cellY));
                }

                // un croisement appartient aux deux tableaux : il est colorié
                // quand on pose un mur vertical OU horizontal qui passe par lui
                if (y % 2 != 0) {
                    m_horizontalWalls[(((y - 1) / 2) * m_size + x) * 3] = button;
                }
                if (x % 2 != 0) {
                    m_verticalWalls[(y * m_size + (x - 1) / 2) * 3] = button;
                }

                if (isVerticalWall) {
                    int wallX = (x - 1) / 2;
                    int wallY = y / 2;
                    button.addActionListener(actionEvent ->
                            placeWall(wallX, wallY, Orientation.VERTICAL, Color.RED));

                    button.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (!gameModel.hasWall(new Wall(new Position(wallX, wallY), Orientation.VERTICAL))) {
                                // la souris vient d'entrer sur le bouton
                                if (gameModel.canPlaceWall(new Wall(new Position(wallX, wallY), Orientation.VERTICAL))) {
                                    paintWall(wallX, wallY, Orientation.VERTICAL, Color.LIGHT_GRAY);
                                }
                            }
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            if (!gameModel.hasWall(new Wall(new Position(wallX, wallY), Orientation.VERTICAL))) {
                                // la souris vient de sortir du bouton
                                if (gameModel.canPlaceWall(new Wall(new Position(wallX, wallY), Orientation.VERTICAL))) {
                                    paintWall(wallX, wallY, Orientation.VERTICAL, Color.WHITE);
                                }
                            }
                        }
                    });

                } else if (isHorizontalWall) {
                    int wallX = x / 2;
                    int wallY = (y - 1) / 2;
                    button.addActionListener(actionEvent ->
                            placeWall(wallX, wallY, Orientation.HORIZONTAL, Color.RED));

                    button.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (!gameModel.hasWall(new Wall(new Position(wallX, wallY), Orientation.HORIZONTAL))) {
                                // la souris vient d'entrer sur le bouton
                                if (gameModel.canPlaceWall(new Wall(new Position(wallX, wallY), Orientation.HORIZONTAL))) {
                                    paintWall(wallX, wallY, Orientation.HORIZONTAL, Color.LIGHT_GRAY);
                                }
                            }
                        }

                        @Override
                        public void mouseExited(MouseEvent e) {
                            if (!gameModel.hasWall(new Wall(new Position(wallX, wallY), Orientation.HORIZONTAL))) {
                                if (gameModel.canPlaceWall(new Wall(new Position(wallX, wallY), Orientation.HORIZONTAL))) {
                                    // la souris vient de sortir bouton
                                    paintWall(wallX, wallY, Orientation.HORIZONTAL, Color.WHITE);
                                }
                            }
                        }
                    });
                }

                int width = (x % 2 == 0) ? CELL_SIZE : WALL_THICKNESS;
                int height = (y % 2 == 0) ? CELL_SIZE : WALL_THICKNESS;
                Dimension size = new Dimension(width, height);
                button.setPreferredSize(size);
                button.setMinimumSize(size); // sinon GridBagLayout l'écrasé si la fenêtre est trop petite

                GridBagConstraints gbc = new GridBagConstraints();
                gbc.gridx = x;
                gbc.gridy = y;
                gbc.fill = GridBagConstraints.BOTH;
                gbc.insets = new Insets(1, 1, 0, 0); // 1 px de fond noir à gauche et au-dessus
                panelBoard.add(button, gbc);
            }
        }
        // GridBagLayout avec un seul composant sans poids : le plateau est centré
        JPanel boardContainer = new JPanel(new GridBagLayout());
        boardContainer.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        boardContainer.add(panelBoard);
        add(boardContainer, BorderLayout.CENTER);

        m_statsPanel = switch (gameModel.getGameMode()) {
            case NORMAL -> new NormalStatsPanel(gameModel);
            case PACMAN -> new PacmanStatsPanel(gameModel);
        };
        m_statsPanel.refresh();
        add(m_statsPanel, BorderLayout.EAST);

        refreshPawns();
        refreshWalls(); // murs deja poses par le modele (murs fixes du mode Pac-Man)
        refreshReachableCells();

        // la vue est prévenue à chaque fois que c'est le tour d'un joueur
        for (PlayerModel player : gameModel.getPlayers()) {
            player.addTurnObserver(this);
        }

        setVisible(true);
    }

    /**
     * Interroge le modele pour connaitre le joueur actuel et colorie en vert clair
     * les cases sur lesquelles il peut se deplacer.
     */
    public void refreshReachableCells() {
        Board board = m_gameModel.getBoard();
        PlayerModel currentPlayer = m_gameModel.getCurrentPlayer();
        Position position = currentPlayer.getPosition();

        // on remet toutes les cases à l'état normal
        for (int i = 0; i < m_cells.length; i++) {
            m_reachableCells[i] = false;
            m_cells[i].setBackground(CELL_COLOR);
        }

        // un pion ne se deplace que d'une case vers le nord, le sud, l'est ou l'ouest
        Side[] directions = {Side.NORTH, Side.SOUTH, Side.EAST, Side.WEST};
        for (Side side : directions) {
            if (board.canMove(position, side)) {
                Position destination = neighbour(position, side);
                int index = destination.getY() * m_boardSize + destination.getX();
                m_reachableCells[index] = true;
                m_cells[index].setBackground(REACHABLE_CELL_COLOR);
            }
        }
    }

    // case voisine de position dans la direction donnee
    private static Position neighbour(Position position, Side side) {
        return switch (side) {
            case NORTH -> new Position(position.getX(), position.getY() - 1);
            case SOUTH -> new Position(position.getX(), position.getY() + 1);
            case EAST -> new Position(position.getX() + 1, position.getY());
            case WEST -> new Position(position.getX() - 1, position.getY());
            case MIDDLE -> position;
        };
    }

    private void onCellClicked(int x, int y) {
        // le clic ne fait rien si le joueur actuel ne peut pas aller sur cette case
        if (!m_reachableCells[y * m_boardSize + x]) {
            return;
        }
        m_controller.movePawn(new Position(x, y));

    }

    /**
     * Relit la position des pions dans le modele et redessine les cases.
     * La vue ne fait que consulter le modele.
     */
    public void refreshPawns() {
        Board board = m_gameModel.getBoard();
        for (int y = 0; y < m_boardSize; y++) {
            for (int x = 0; x < m_boardSize; x++) {
                Position position = new Position(x, y);
                PlayerModel pawn = board.getPawnAt(position);
                Color color = (pawn == null) ? null : pawnColor(pawn.getStartingSide());
                CellButton cell = m_cells[y * m_boardSize + x];
                cell.setPawnColor(color);
                cell.setGum(board.hasGum(position)); // les pac-gommes mangees disparaissent
            }
        }
    }

    /**
     * Relit les murs poses dans le modele et les dessine.
     * La vue ne fait que consulter le modele.
     */
    public void refreshWalls() {
        Orientation[] orientations = {Orientation.HORIZONTAL, Orientation.VERTICAL};
        for (int y = 0; y < m_boardSize - 1; y++) {
            for (int x = 0; x < m_boardSize - 1; x++) {
                for (Orientation orientation : orientations) {
                    if (m_gameModel.hasWall(new Wall(new Position(x, y), orientation))) {
                        paintWall(x, y, orientation, Color.RED);
                    }
                }
            }
        }
    }

    // la couleur d'un pion est choisie par la vue, selon son cote de depart
    // (visible dans le package : les panneaux de statistiques réutilisent les memes couleurs).
    static Color pawnColor(Side side) {
        return switch (side) {
            case NORTH -> new Color(220, 40, 40);    // rouge
            case SOUTH -> new Color(40, 90, 220);    // bleu
            case EAST -> new Color(40, 170, 70);     // vert
            case WEST -> Color.PINK;    // jaune
            case MIDDLE -> new Color(235, 190, 30);
        };
    }

    public void paintWall(int x, int y, Orientation orientation, Color color) {
        int index = 0;
        int index1 = 0;
        int index2 = 0;

        JButton[] array = null;
        switch (orientation) {
            case HORIZONTAL:
                x *= 2;
                index = (x + m_size * y) * 3;
                index1 = (x + 1 + m_size * y) * 3;
                index2 = (x + 2 + m_size * y) * 3;
                array = m_horizontalWalls;
                break;
            case VERTICAL:
                y *= 2;
                index = (x + m_size * y) * 3;
                index1 = (x + m_size * (y + 1)) * 3;
                index2 = (x + m_size * (y + 2)) * 3;
                array = m_verticalWalls;
                break;
        }

        // pour éviter de tester un mur qui impliquerait des murs en dehors du plateau
        if (index >= array.length || index1 >= array.length || index2 >= array.length) {
            return;
        }

//        for (int i = 0; i < m_size * m_size; i++) {
        JButton wall = array[index];
        JButton wall1 = array[index1];
        JButton wall2 = array[index2];

        if (wall != null) {
            wall.setBackground(color);
            wall1.setBackground(color);
            wall2.setBackground(color);
        }
    }

    public void placeWall(int x, int y, Orientation orientation, Color color) {


        // on enregistre le mur dans le modèle ; s'il est refusé, on ne dessine rien
        Wall wallToPlace = new Wall(new Position(x, y), orientation);
        if (!m_gameModel.canPlaceWall(wallToPlace)) {
            return;
        }

        m_controller.placeWall(wallToPlace);
        paintWall(x, y, orientation, color);
    }

    @Override
    public void updateHumanTurn(PlayerModel player) {
        refreshPawns();
        refreshReachableCells();
        m_statsPanel.refresh();
    }
}
