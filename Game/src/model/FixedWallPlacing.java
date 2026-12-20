package model;

import java.util.List;

public class FixedWallPlacing implements WallPlacingStrategy {
    @Override
    public List<Wall> getWallsToPlace() {
        return List.of(
                new Wall(new Position(1, 2), Orientation.HORIZONTAL),
                new Wall(new Position(2, 7), Orientation.HORIZONTAL),
                new Wall(new Position(6, 3), Orientation.HORIZONTAL),
                new Wall(new Position(6, 6), Orientation.VERTICAL),
                new Wall(new Position(1, 5), Orientation.VERTICAL),
                new Wall(new Position(4, 1), Orientation.VERTICAL)
        );
    }
}
