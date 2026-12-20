package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;


public class Board {

    private int m_boardSize; // la taille du board
    private ArrayList<PlayerModel> m_pawns = new ArrayList<>(); // uniquement les pions poses
    private ArrayList<Wall> m_walls = new ArrayList<>(); // uniquement les murs poses
    private ArrayList<Position> m_gumsOnBoard = new ArrayList<>(); // uniquement les gums poses

    public Board(int size) {
        m_boardSize = size;
    }

    public void movePawn(Position startingPosition, Position endPosition) {
        PlayerModel pawn = getPawnAt(startingPosition);
        if (pawn == null) {
            return;
        }
        pawn.setPosition(endPosition);
    }

    /**
     * Enregistre le mur sur le plateau s'il est autorise.
     *
     * @return true si le mur a ete pose, false sinon
     */
    public boolean placeWall(Wall wall) {
        if (!canPlaceWall(wall)) {
            return false;
        }
        m_walls.add(wall);
        return true;
    }

    // retire un mur pose (utilise pour annuler un mur d'essai, voir Game.canPlaceWall)
    public void removeWall(Wall wall) {
        m_walls.remove(wall);
    }

    /**
     * Depuis la case start, peut-on encore atteindre le cote goal ?
     * Parcours en largeur : on avance de case voisine en case voisine tant qu'aucun mur ne bloque.
     * Les pions ne bloquent pas le chemin : ils se deplacent.
     */
    public boolean canReach(Position start, Side goal) {
        Side[] directions = {Side.NORTH, Side.SOUTH, Side.EAST, Side.WEST};
        List<Position> visited = new ArrayList<>();
        Deque<Position> toVisit = new ArrayDeque<>();
        visited.add(start);
        toVisit.add(start);

        while (!toVisit.isEmpty()) {
            Position current = toVisit.poll();
            if (isPositionOnSide(current, goal)) {
                return true;
            }
            for (Side direction : directions) {
                Position next = neighbour(current, direction);
                if (posInsideBoard(next) && !visited.contains(next) && !isBlockedByWall(current, direction)) {
                    visited.add(next);
                    toVisit.add(next);
                }
            }
        }
        return false; // toutes les cases accessibles ont ete vues, aucune n'est sur le cote d'arrivee
    }


    /**
     * Un mur en (x, y) est rattache a la case (x, y) :
     * - VERTICAL   : longe le cote est des cases (x, y) et (x, y + 1)
     * - HORIZONTAL : longe le cote sud des cases (x, y) et (x + 1, y)
     * Un vertical et un horizontal a la meme position se croiseraient en leur milieu.
     */
    public boolean canPlaceWall(Wall wall) {
        Position pos = wall.getPosition();
        int x = pos.getX();
        int y = pos.getY();

        // le mur fait 2 cases de long et doit rester dans le plateau
        // (pas de mur sur la derniere colonne / derniere ligne)
        if (x < 0 || y < 0 || x >= getBoardWidth() - 1 || y >= getBoardHeight() - 1) {
            return false;
        }

        // s'il y a deja un mur (de n'importe quelle orientation) a cette position :
        // soit chevauchement exact, soit croisement des deux murs
        // résultat on peut pas placer de mur
        if (hasWall(pos, Orientation.HORIZONTAL) || hasWall(pos, Orientation.VERTICAL)) {
            return false;
        }

        switch (wall.getOrientation()) {
            case VERTICAL:
                // pas de mur vertical sur la case au dessus ni en dessous
                return !hasWall(new Position(x, y - 1), Orientation.VERTICAL)
                        && !hasWall(new Position(x, y + 1), Orientation.VERTICAL);
            case HORIZONTAL:
                // pas de mur horizontal sur la case a gauche ni a droite
                return !hasWall(new Position(x - 1, y), Orientation.HORIZONTAL)
                        && !hasWall(new Position(x + 1, y), Orientation.HORIZONTAL);
            default:
                return false;
        }
    }

    public int getBoardWidth() {
        return m_boardSize;
    }

    public int getBoardHeight() {
        return m_boardSize;
    }

    public boolean canMove(Position position, Side side) {
        Position destPosition = neighbour(position, side);

        // seule la case d'arrivee doit etre dans le plateau :
        // un mur hors plateau n'existe pas, hasWall renvoie deja false
        if (!posInsideBoard(destPosition)) {
            return false;
        }

        // case d'arrivee occupee : c'est le pion qui se deplace qui decide s'il peut y aller
        // (Pacman peut manger un fantome, un fantome peut attraper Pacman)
        PlayerModel mover = getPawnAt(position);
        PlayerModel target = getPawnAt(destPosition);
        if (target != null && (mover == null || !mover.canMoveOnto(target))) {
            return false;
        }

        // case d'arrivee avec une pac-gomme : interdite aux fantomes
        if (hasGum(destPosition) && (mover == null || !mover.canWalkOnGum())) {
            return false;
        }

        return !isBlockedByWall(position, side);
    }

    /**
     * Ligne de mire : les deux cases sont sur la meme ligne ou la meme colonne
     * et aucun mur ne se trouve entre elles. Les pions ne bloquent pas la vue
     * (regle : un fantome ne bloque pas la ligne de mire d'un autre fantome).
     */
    public boolean hasLineOfSight(Position from, Position to) {
        Side direction;
        if (from.getX() == to.getX() && from.getY() > to.getY()) {
            direction = Side.NORTH;
        } else if (from.getX() == to.getX() && from.getY() < to.getY()) {
            direction = Side.SOUTH;
        } else if (from.getY() == to.getY() && from.getX() > to.getX()) {
            direction = Side.WEST;
        } else if (from.getY() == to.getY() && from.getX() < to.getX()) {
            direction = Side.EAST;
        } else {
            return false; // ni meme ligne ni meme colonne (ou meme case)
        }

        // on avance case par case vers la cible : le premier mur rencontré coupe la vue
        while (!from.equals(to)) {
            if (isBlockedByWall(from, direction)) {
                return false;
            }
            from = neighbour(from, direction);
        }
        return true;
    }

    // case voisine dans la direction donnee (peut etre hors du plateau)
    private Position neighbour(Position position, Side side) {
        int x = position.getX();
        int y = position.getY();
        return switch (side) {
            case NORTH -> new Position(x, y - 1);
            case SOUTH -> new Position(x, y + 1);
            case EAST -> new Position(x + 1, y);
            case WEST -> new Position(x - 1, y);
            case MIDDLE -> position;
        };
    }

    // un mur se trouve-t-il entre la case position et sa voisine dans la direction side ?
    private boolean isBlockedByWall(Position position, Side side) {
        int x = position.getX();
        int y = position.getY();
        switch (side) {
            case NORTH:
                return hasWall(new Position(x, y - 1), Orientation.HORIZONTAL)
                        || hasWall(new Position(x - 1, y - 1), Orientation.HORIZONTAL);
            case SOUTH:
                return hasWall(new Position(x, y), Orientation.HORIZONTAL)
                        || hasWall(new Position(x - 1, y), Orientation.HORIZONTAL);
            case EAST:
                return hasWall(new Position(x, y), Orientation.VERTICAL)
                        || hasWall(new Position(x, y - 1), Orientation.VERTICAL);
            case WEST:
                return hasWall(new Position(x - 1, y), Orientation.VERTICAL)
                        || hasWall(new Position(x - 1, y - 1), Orientation.VERTICAL);
            default:
                return false;
        }
    }


    public boolean hasWall(Position position, Orientation orientation) {
        for (Wall wall : m_walls) {
            if (wall.getX() == position.getX()
                    && wall.getY() == position.getY()
                    && wall.getOrientation() == orientation) {
                return true;
            }
        }
        return false;
    }

    public int getRemainingGums() {
        return m_gumsOnBoard.size();
    }

    public boolean isOnSide(PlayerModel pawn, Side side) {
        return isPositionOnSide(pawn.getPosition(), side);
    }

    // la case est-elle sur le cote donne du plateau ?
    private boolean isPositionOnSide(Position position, Side side) {
        return switch (side) {
            case Side.NORTH -> position.getY() == 0;
            case Side.SOUTH -> position.getY() == getBoardHeight() - 1;
            case Side.WEST -> position.getX() == 0;
            case Side.EAST -> position.getX() == getBoardWidth() - 1;
            case Side.MIDDLE -> position.getX() == m_boardSize / 2 && position.getY() == m_boardSize / 2;
        };
    }

    public boolean posInsideBoard(Position pos) {
        return (pos.getX() >= 0 && pos.getY() >= 0) && (pos.getX() < getBoardWidth() && pos.getY() < getBoardHeight());
    }

    public void placeGum(Position pos) {
        m_gumsOnBoard.add(pos);
    }

    public void addPawn(PlayerModel player, Position pos) {
        m_pawns.add(player);
    }

    public PlayerModel getPawnAt(Position pos) {
        // Position n'a pas de equals : on compare les coordonnees
        for (PlayerModel player : m_pawns) {
            if (player.getX() == pos.getX() && player.getY() == pos.getY()) {
                return player;
            }
        }
        return null;
    }

    public void removePawn(PlayerModel playerToRemove) {
        for (int i = 0; i < m_pawns.size(); i++) {
            PlayerModel player = m_pawns.get(i);
            if (player.equals(playerToRemove)) {
                m_pawns.remove(i);
                return;
            }
        }
    }

    public boolean hasGum(Position posToFind) {
        for (Position pos : m_gumsOnBoard) {
            if (pos.equals(posToFind)) {
                return true;
            }
        }
        return false;
    }

    public void removeGum(Position posToFind) {
        for (int i = 0; i < m_gumsOnBoard.size(); i++) {
            Position pos = m_gumsOnBoard.get(i);
            if (pos.equals(posToFind)) {
                m_gumsOnBoard.remove(i);
            }
        }
    }


    // Retourne la position de la case du milieu du coté indiqué
    public Position sideAsPosition(Side side) {
        int middle = getBoardWidth() / 2;

        return switch (side) {
            case NORTH -> new Position(middle, 0);
            case SOUTH -> new Position(middle, getBoardHeight() - 1);
            case EAST -> new Position(getBoardWidth() - 1, middle);
            case WEST -> new Position(0, middle);
            case MIDDLE -> new Position(middle, middle);
        };
    }
}
