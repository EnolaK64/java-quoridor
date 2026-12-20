package model;

import java.util.List;
public class FixedWallPlacing implements WallPlacingStrategy {
    @Override
    public List<ActionWall> getWallsToPlace(){
        return List.of(
                new ActionWall(new Position(1, 2), Orientation.HORIZONTAL),
                new ActionWall(new Position(6, 2), Orientation.HORIZONTAL),
                new ActionWall(new Position(1, 6), Orientation.HORIZONTAL),
                new ActionWall(new Position(6, 6), Orientation.HORIZONTAL),
                new ActionWall(new Position(3, 4), Orientation.VERTICAL),
                new ActionWall(new Position(5, 4), Orientation.VERTICAL)
        );

    }
}
