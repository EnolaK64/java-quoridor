package model;

public class FixedWallPlacing implements WallPlacingStrategy {
    @Override
    public ActionWall[] getWallsToPlace() {
        return new ActionWall[0];
    }
}
