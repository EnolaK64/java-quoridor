
import controller.GameController;
import model.*;
import view.GameConfigurationPanel;
import view.GameWindow;

public class Application {
    public static void main(String[] args) {
        
        Game gameModel = new Game();
//        gameModel.setupNewGame(new GameConfig(GameMode.NORMAL,SizeBoard.SMALL,2, new FixedWallPlacing()));
        GameController controller = new GameController(gameModel);
        GameWindow window = new GameWindow(controller, gameModel);
        gameModel.addObserver(window);

//        GameConfigurationPanel configPanel = new GameConfigurationPanel(controller);
    }
}
