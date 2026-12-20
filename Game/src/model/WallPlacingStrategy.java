package model;
import java.util.List;
public interface WallPlacingStrategy {
    List<ActionWall> getWallsToPlace();
}
