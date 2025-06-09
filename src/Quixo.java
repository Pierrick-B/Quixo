import boardifier.control.Logger;
import boardifier.model.GameException;
import boardifier.control.StageFactory;
import boardifier.model.Model;
import controller.QuixoController;
import view.QuixoView;
import view.QuixoRootPane;
import javafx.application.Application;
import javafx.stage.Stage;

public class Quixo extends Application {
    
    private static int mode; // 0=humain vs humain, 1=humain vs IA, 2=IA vs IA
    
    public static void main(String[] args) {
        Logger.setLevel(Logger.LOGGER_DEBUG);
        
        if (args.length >= 1) {
            try {
                mode = Integer.parseInt(args[0]);
                if ((mode < 0) || (mode > 2)) mode = 0;
            } catch (NumberFormatException e) {
                mode = 0;
            }
        }
        
        launch(args);
    }
    
    @Override
    public void start(Stage stage) throws Exception {
        Logger.setLevel(Logger.LOGGER_DEBUG);
        
        Model model = new Model();
        
        if (mode == 0) {
            model.addHumanPlayer("player1");
            model.addHumanPlayer("player2");
        } else if (mode == 1) {
            model.addHumanPlayer("player");
            model.addComputerPlayer("computer");
        } else if (mode == 2) {
            model.addComputerPlayer("computer1");
            model.addComputerPlayer("computer2");
        }

        StageFactory.registerModelAndView("quixo", "model.QuixoStageModel", "view.QuixoStageView");
        
        QuixoRootPane rootPane = new QuixoRootPane();
        
        QuixoView view = new QuixoView(model, stage, rootPane);
        QuixoController control = new QuixoController(model, view);
        
        if (mode == 1) {
            control.addBotMode(new int[]{0});
        } else if (mode == 2) {
            control.addBotMode(new int[]{0, 1});
        }
        
        control.setFirstStageName("quixo");
        stage.setTitle("Quixo");
        stage.show();
    }
}
