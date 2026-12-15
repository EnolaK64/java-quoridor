
import controller.GameController;
import model.Game;
import view.GameConfigurationPanel;
import view.GameWindow;

public class Application {
    public static void main(String[] args) {
        
        Game gameModel = new Game();
        GameController controller = new GameController(gameModel);

        GameWindow window = new GameWindow(controller, gameModel);
//        GameConfigurationPanel configPanel = new GameConfigurationPanel(controller);
    }
}
