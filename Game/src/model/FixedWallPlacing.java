package model;

import java.util.List;
public class FixedWallPlacing implements WallPlacingStrategy {
    @Override
    public List<ActionWall> getWallsToPlace(){
        return List.of(
                new ActionWall(new Position(1, 2), Orientation.HORIZONTAL),
                new ActionWall(new Position(1, 2), Orientation.HORIZONTAL),
            new ActionWall(new Position(1, 2), Orientation.HORIZONTAL),
            new ActionWall(new Position(1, 2), Orientation.HORIZONTAL),
            new ActionWall(new Position(1, 2), Orientation.VERTICAL),
            new ActionWall(new Position(1, 2), Orientation.VERTICAL),
        );

        }
    }
}
